#pragma once
#include <stdint.h>

// Successful, paced Present completions. Includes time spent in background.
struct PresentWindow {
    uint64_t start = 0, previous = 0, longest = 0;
    unsigned intervals = 0;
    bool active = false;

    bool sample(uint64_t now, double& fps, double& max_ms) {
        if (!active || now < previous) {
            start = previous = now;
            longest = intervals = 0;
            active = true;
            return false;
        }
        if (now - previous > longest) longest = now - previous;
        previous = now;
        if (++intervals < 300) return false;
        bool valid = now > start;
        if (valid) {
            fps = 300e9 / (now - start);
            max_ms = longest / 1e6;
        }
        start = now;
        longest = intervals = 0;
        return valid;
    }
};
