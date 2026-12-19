# Simplified Chinese character descriptions

When Verbosity > Speak letters phonetically is on, Backtalk says a word after a Chinese character
that tells it apart from others that sound the same, such as "大小的大" after 大. Backtalk had
these words for Traditional Chinese only. Phones set to Simplified Chinese got the Traditional
words, and characters that exist only in Simplified Chinese were described as "the simplified
form of" a Traditional one.

`make_zh_cn_phonetic_letters.py` writes `talkback/src/main/res/raw/phonetic_letters_zh_cn.json`,
with a description for each of about 12,800 Simplified characters, and for about 3,100
Traditional ones, which end in "，繁体字". It makes them from the Taiwan
table (zh-TW) in `phonetic_letters.json`, converted to Simplified characters and mainland wording
with [OpenCC](https://github.com/BYVoid/OpenCC), through opencc-python-reimplemented 0.1.7. The
script's comments say how to run it and how it picks a description.

The zh-TW table comes from TalkBack. OpenCC's dictionaries are used under the Apache License 2.0,
the same license as Backtalk.
