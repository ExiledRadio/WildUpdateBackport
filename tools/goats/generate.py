"""Assets for stream Gt: the boat advancement and goat settings' lines, from Caves & Cliffs Backport.

    python -I tools/goats/generate.py [path to CavesAndCliffsBackport]

The goat itself (sounds, texture, name, subtitles) is Backport Core's since Core 1.6.0; this mod keeps only the
owner's boat advancement lines and its settings' lines (config.<ours>.goats.*), renamed.
"""
import os
import sys

sys.path.insert(0, os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
import assets  # noqa: E402

M = assets.MODID
CC = "cavesandcliffsbackport"
ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
SRC = sys.argv[1] if len(sys.argv) > 1 else os.path.join(os.path.dirname(ROOT), "CavesAndCliffsBackport")
CC_ASSETS = os.path.join(SRC, "src", "main", "resources", "assets", CC)


def ours(text):
    return text.replace(CC + ":", M + ":").replace("." + CC + ".", "." + M + ".")


# English: the owner's goat section and its goat settings, renamed.
lines = []
for line in open(os.path.join(CC_ASSETS, "lang", "en_us.lang"), encoding="utf-8").read().split("\n"):
    key = line.split("=", 1)[0]
    if key.endswith("ride_a_boat_with_a_goat.title") or key.endswith("ride_a_boat_with_a_goat.description") \
            or key.startswith("config.%s.goats" % CC):
        lines.append(ours(line))
# Our settings say when they apply.
lines = [l.replace("Goats and screaming goats.", "Goats and screaming goats, when Caves & Cliffs (which owns them) is not installed.")
         if l.startswith("config.%s.goats.tooltip=" % M) else l for l in lines]
lines = [("config.%s.goats.enabled.tooltip=Goats, when Caves & Cliffs is not installed (with it, its goats are used). "
          "Off, nothing is registered." % M) if l.startswith("config.%s.goats.enabled.tooltip=" % M) else l for l in lines]
assets.merge_lang("goats", sorted(set(lines)))
print("goats: %d lang lines" % len(lines))
