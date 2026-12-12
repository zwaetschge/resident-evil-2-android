#include "../android/native/fault_access.h"
#include <assert.h>

static void check(void *p, size_t len, const char *op, unsigned width)
{
    re2_access a = re2_fault_access(p, len);
    assert(!strcmp(a.access, op) && a.bytes == width);
}

int main(void)
{
    struct record { uint32_t magic, size; uint64_t value; };
    struct record r[] = {{0x46508001, 16, 0}, {0x45535201, 16, 0x92000004}};
    check(r, sizeof r, "read", 0);
    r[1].value |= 64;
    check(r, sizeof r, "write", 0);
    for (unsigned i = 0; i < 4; i++) {
        r[1].value = 0x93000004u | (i << 22);
        check(r, sizeof r, "read", 1u << i);
    }
    r[1].value = 0x82000004;
    check(r, sizeof r, "execute", 0);
    r[1].value = 0x92000104;
    check(r, sizeof r, "unknown", 0);
    r[1].value = 0x92000004;
    for (size_t i = 0; i < sizeof r; i++) check(r, i, "unknown", 0);
    r[0].size = 0;
    check(r, sizeof r, "unknown", 0);
    r[0].size = UINT32_MAX;
    check(r, sizeof r, "unknown", 0);
    r[0].magic = 0;
    r[0].size = 16;
    check(r, sizeof r, "unknown", 0);
    check(NULL, 0, "unknown", 0);
}
