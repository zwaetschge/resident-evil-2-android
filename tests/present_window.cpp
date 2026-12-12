#include "../gfx/present_window.h"
#include <cassert>
int main() {
    PresentWindow w;
    double fps, gap;
    uint64_t t = 0;
    assert(!w.sample(t, fps, gap));
    for (int i=1; i<=600; ++i) {
        t += i==300 ? 1010000000 : 10000000;
        bool ready = w.sample(t, fps, gap);
        assert(ready == (i%300 == 0));
        if (i==300) assert(fps==75 && gap==1010);
        if (i==600) assert(fps==100 && gap==10);
    }
    assert(!w.sample(0, fps, gap));
}
