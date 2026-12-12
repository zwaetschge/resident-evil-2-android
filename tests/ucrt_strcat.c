/* Linux: cc -O2 -ffunction-sections -fdata-sections -Wl,--gc-sections
 * -Iruntime/src -Iruntime/include tests/ucrt_strcat.c -o /tmp/test-cat && /tmp/test-cat */
#include "../runtime/src/ucrt.c"
#include <assert.h>
#include <sys/mman.h>

void w64_register(const w64_export_t *tab) { (void)tab; }

static unsigned append(char *dst, size_t cap, const char *src)
{
    CPU c = { .rcx = (uintptr_t)dst, .rdx = cap, .r8 = (uintptr_t)src };
    ucrt_strcat_s_(&c);
    assert(c.rsp == 8);
    return c.rax;
}

int main(void)
{
    char text[8] = "12";
    assert(!append(text, 5, "34") && !strcmp(text, "1234"));
    assert(append(text, 5, "x") == ERANGE && !text[0]);
    assert(append(NULL, 0, "x") == EINVAL);

    /* Put four non-NUL bytes immediately before an inaccessible page. */
    size_t n = sysconf(_SC_PAGESIZE);
    char *p = mmap(NULL, 2*n, PROT_READ | PROT_WRITE, MAP_PRIVATE | MAP_ANONYMOUS, -1, 0);
    assert(p != MAP_FAILED);
    int rc = mprotect(p+n, n, PROT_NONE);
    assert(rc == 0);
    char *edge = p+n-4;
    memcpy(edge, "abcd", 4);
    assert(append(edge, 4, "x") == EINVAL && !edge[0]);
    memcpy(edge, "abcd", 4);
    assert(append(text, 4, edge) == ERANGE && !text[0]);
    strcpy(text, "12");
    assert(append(text, 4, NULL) == EINVAL && !text[0]);
    munmap(p, 2*n);
}
