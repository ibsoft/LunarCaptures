#!/bin/bash
set -eu
binary=$(mktemp)
trap 'rm -f "$binary"' EXIT
g++ -std=c++17 -Wall -Werror -I"$JAVA_HOME/include" -I"$JAVA_HOME/include/linux" tests/buffers.cpp -o "$binary"
"$binary"
g++ -std=c++17 -Wall -Wextra -Werror -fsanitize=address,undefined -fno-omit-frame-pointer tests/quality.cpp -o "$binary"
"$binary"
g++ -std=c++17 -Wall -Wextra -Werror -fsanitize=address,undefined -fno-omit-frame-pointer tests/stacking.cpp -o "$binary"
"$binary"
g++ -std=c++17 -Wall -Wextra -Werror -fsanitize=address,undefined -fno-omit-frame-pointer tests/wavelet.cpp -o "$binary"
"$binary"
g++ -std=c++17 -Wall -Wextra -Werror -fsanitize=address,undefined -fno-omit-frame-pointer tests/restoration.cpp -o "$binary"
"$binary"
