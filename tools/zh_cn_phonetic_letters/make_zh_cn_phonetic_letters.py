#!/usr/bin/env python3
"""Writes the Simplified Chinese character descriptions that Backtalk speaks.

When you move through text by character, or pause on a key of the keyboard, Backtalk can say a
word that tells the character apart from others that sound the same, such as "大小的大" for 大.
The descriptions are made from the Taiwan table (zh-TW) in
talkback/src/main/res/raw/phonetic_letters.json, converted to Simplified characters and mainland
wording with OpenCC. Install the converter at the version pinned here, so that the file comes out
the same each time, and run the script from the repository's root:

    python3 -m pip install opencc-python-reimplemented==0.1.7
    python3 tools/zh_cn_phonetic_letters/make_zh_cn_phonetic_letters.py

It writes talkback/src/main/res/raw/phonetic_letters_zh_cn.json, which maps each Simplified
character, and each Traditional one, to its description. Backtalk adds it to the zh-CN table of phonetic_letters.json, which
has only the Latin letters.

Each Simplified character gets the description of the Traditional character that it comes from.
When it comes from more than one, such as 发 from 發 and 髮, the first that OpenCC lists is used,
which is the most common one: 发 is described as 发展的发, not 头发的发. A description that is a
word with the character in it becomes "<word>的<character>". Others, such as those that say how
a rare character is written, are converted as they are, without the note that a character is the
Simplified form of another. OVERRIDES replaces the few common characters whose zh-TW description
doesn't convert, such as 着, which zh-TW describes by 著作, a word that keeps 著 in Simplified
Chinese.

A Traditional character gets its own zh-TW description in Simplified characters, followed by
"，繁体字", so that 髮 is "头发的发，繁体字" and 发 is "发展的发". Without it, a phone set to
Simplified Chinese would describe 髮 from the zh table, in Traditional wording, with nothing to
tell it from 发. A character counts as Traditional when OpenCC converts it to another one and
doesn't also list it as Simplified, as it does 乾 and 於, which the mainland writes in some words.
苧 is left out too, because it's the Simplified form of 薴.
"""

import json
import re
import unicodedata
from pathlib import Path

import opencc
from opencc import OpenCC

SOURCE = Path("talkback/src/main/res/raw/phonetic_letters.json")
OUTPUT = Path("talkback/src/main/res/raw/phonetic_letters_zh_cn.json")

# Traditional characters to Simplified ones, and Taiwan wording to mainland wording, such as
# 軟體 to 软件.
to_mainland = OpenCC("tw2sp")
# Characters only, for a word whose mainland wording leaves out the character described.
to_simplified = OpenCC("t2s")

# Descriptions of common characters whose zh-TW one doesn't convert, or converts to a word that
# isn't the usual one on the mainland.
OVERRIDES = {
    # zh-TW describes 著 by 著作, which keeps 著 in Simplified Chinese.
    "着": "着急的着",
    # OpenCC lists 鍾 before 鐘, and 裏 before 里, which gave 钟情 and 表里如一.
    "钟": "时钟的钟",
    "里": "这里的里",
    # The mainland writes 沈重 as 沉重. 沈阳 comes from 瀋陽.
    "沈": "沈阳的沈",
    # From 籤詩, a Taiwanese temple word, rather than 簽名.
    "签": "签名的签",
}

# What follows the description of a Traditional character.
TRADITIONAL_NOTE = "，繁体字"

# The note that ends a description of a Simplified character, which says nothing in a table of
# Simplified characters.
SIMPLIFIED_NOTE = re.compile(r"，?简体字$")

# A description of a Simplified character by the Traditional one it comes from, such as
# "(參與的與，簡體字)" for 与 or "(千萬的萬之簡寫)" for 万.
SIMPLIFIED_FORM = re.compile(r"^(.+)的(.)(?:，簡體字|之簡寫|的簡寫)$")


def is_han(char):
    return len(char) == 1 and unicodedata.name(char, "").startswith("CJK")


def traditional_forms():
    """Maps each Simplified character to the Traditional ones it comes from, most common first."""
    dictionary = Path(str(opencc.__file__)).parent / "dictionary"
    forms = {}
    with open(dictionary / "STCharacters.txt", encoding="utf-8") as lines:
        for line in lines:
            simplified, traditional = line.rstrip("\n").split("\t")
            forms[simplified] = traditional.split(" ")
    return forms


def simplified_forms():
    """Maps each Traditional character to the Simplified ones it can be written as."""
    dictionary = Path(str(opencc.__file__)).parent / "dictionary"
    forms = {}
    with open(dictionary / "TSCharacters.txt", encoding="utf-8") as lines:
        for line in lines:
            traditional, simplified = line.rstrip("\n").split("\t")
            forms[traditional] = simplified.split(" ")
    return forms


def word_with(word, char):
    """Converts a word with char in it, or returns None if the result leaves char out."""
    for convert in (to_mainland, to_simplified):
        converted = convert.convert(word)
        if char in converted:
            return converted
    return None


def describe(traditional, simplified, description):
    """Returns how to describe simplified, from description, the zh-TW one of traditional."""
    return SIMPLIFIED_NOTE.sub("", convert_description(traditional, simplified, description))


def convert_description(traditional, simplified, description):
    if description.startswith("(") and description.endswith(")"):
        description = description[1:-1]
        form = SIMPLIFIED_FORM.match(description)
        if form:
            word = word_with(form.group(1), simplified)
            if word:
                return f"{word}的{simplified}"
        return to_mainland.convert(description)
    if description == "數字" + traditional:
        return to_simplified.convert(description)
    if traditional in description:
        word = word_with(description, simplified)
        if word:
            return f"{word}的{simplified}"
    return to_mainland.convert(description)


def main():
    taiwan = json.loads(SOURCE.read_text(encoding="utf-8"))["zh-TW"]
    forms = traditional_forms()
    simplified_chars = {to_simplified.convert(char) for char in taiwan if is_han(char)}
    simplified_chars = {char for char in simplified_chars if is_han(char)}

    descriptions = {}
    for simplified in sorted(simplified_chars):
        for traditional in forms.get(simplified, [simplified]):
            if traditional in taiwan and to_simplified.convert(traditional) == simplified:
                descriptions[simplified] = describe(traditional, simplified, taiwan[traditional])
                break
        else:
            if simplified in taiwan:
                descriptions[simplified] = describe(simplified, simplified, taiwan[simplified])

    descriptions.update(OVERRIDES)

    simplified_of = simplified_forms()
    for traditional in sorted(char for char in taiwan if is_han(char)):
        simplified = to_simplified.convert(traditional)
        if (
            simplified == traditional
            or traditional in simplified_of.get(traditional, [])
            or traditional in descriptions
        ):
            continue
        descriptions[traditional] = (
            describe(traditional, simplified, taiwan[traditional]) + TRADITIONAL_NOTE
        )
    OUTPUT.write_text(
        json.dumps(descriptions, ensure_ascii=False, indent=2, sort_keys=True) + "\n",
        encoding="utf-8",
        newline="\n",
    )
    print(f"Wrote {len(descriptions)} descriptions to {OUTPUT}")


if __name__ == "__main__":
    main()
