#pragma once
#include <stdint.h>
#include <stddef.h>
#include <string.h>

/* Android arm64 ucontext contains a bounded sequence of _aarch64_ctx records.
 * Inspect only record headers and the exception syndrome. Never dereference
 * the fault address, PC, guest registers or an EXTRA_CONTEXT pointer. */
typedef struct {
    const char *access;
    unsigned bytes; /* zero unless the syndrome specifies a valid size */
} re2_access;

static inline re2_access re2_fault_access(const void *records, size_t remaining)
{
    const unsigned char *p = records;
    const re2_access unknown = { "unknown", 0 };
    while (p && remaining >= 16) {
        uint32_t magic, size;
        memcpy(&magic, p, 4);
        memcpy(&size, p + 4, 4);
        if (!magic || size < 16 || size > remaining || (size & 15)) break;
        if (magic == 0x45535201u) { /* ESR_MAGIC */
            uint64_t esr;
            memcpy(&esr, p + 8, 8);
            unsigned ec = (esr >> 26) & 63;
            if (ec == 0x20) return (re2_access){ "execute", 0 };
            if (ec != 0x24 || (esr & (1u << 8))) return unknown; /* not a user data abort, or cache maintenance */
            unsigned width = (esr & (1u << 24)) ? 1u << ((esr >> 22) & 3) : 0;
            return (re2_access){ (esr & (1u << 6)) ? "write" : "read", width };
        }
        p += size;
        remaining -= size;
    }
    return unknown;
}
