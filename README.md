shotdiff
========

Screenshot diff for CI (2024). The visual-regression
check our app needed: a baseline PNG in the repo,
a new one from the test run, and an answer to
"did the pixels change, and where".

What it does
------------
    shotdiff compare --base a.png --new b.png \
        --tolerance 2 --out report.html

* tolerance: per-channel abs diff, a pixel is
  "different" when any channel exceeds it
* a 1px border of any image is ignored (the
  window manager draws the status bar)
* the report is one HTML file: the two images
  side by side, the diff heatmap, a count and
  the bounding box of the changed area
* exit code: 0 = same, 1 = different, 2 = usage

Rules
------
* JVM only (java.awt.image); the Android build
  does not need it, CI does
* the report is committed to the PR artifacts,
  not emailed
