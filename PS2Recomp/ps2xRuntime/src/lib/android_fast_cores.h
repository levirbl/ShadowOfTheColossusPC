#pragma once

// Phones mix slow and fast cores. The game thread fills most of one core, and
// the scheduler sometimes moves it to a slow one, where a frame misses its
// vblank. Keep it off the slowest cluster; the scheduler still picks among
// the others. SOTC_ANDROID_FAST_CORES=0 turns it off.
#if defined(__ANDROID__)
#include <sched.h>

#include <algorithm>
#include <cstdio>
#include <cstdlib>
#include <vector>

namespace ps2x::android
{
    // One maximum clock per core, 0 where it is unknown. Empty when there is
    // nothing to choose: one cluster, an unknown clock, or a single fast core.
    inline std::vector<int> fastCores(const std::vector<long> &maxClocks)
    {
        std::vector<int> fast;
        if (maxClocks.empty())
            return fast;
        const long slowest = *std::min_element(maxClocks.begin(), maxClocks.end());
        if (slowest <= 0)
            return fast;
        for (size_t core = 0; core < maxClocks.size(); ++core)
            if (maxClocks[core] > slowest)
                fast.push_back(static_cast<int>(core));
        if (fast.size() < 2)
            fast.clear();
        return fast;
    }

    inline std::vector<long> coreMaxClocks()
    {
        std::vector<long> clocks;
        for (int core = 0; core < CPU_SETSIZE; ++core)
        {
            char path[96];
            std::snprintf(path, sizeof(path), "/sys/devices/system/cpu/cpu%d/cpufreq/cpuinfo_max_freq", core);
            std::FILE *file = std::fopen(path, "r");
            if (!file)
                break;
            long clock = 0;
            if (std::fscanf(file, "%ld", &clock) != 1)
                clock = 0;
            std::fclose(file);
            clocks.push_back(clock);
        }
        return clocks;
    }

    // The calling thread. Threads it starts later inherit the same cores.
    inline bool preferFastCores()
    {
        const char *setting = std::getenv("SOTC_ANDROID_FAST_CORES");
        if (setting && setting[0] == '0')
            return false;
        const std::vector<int> cores = fastCores(coreMaxClocks());
        if (cores.empty())
            return false;
        cpu_set_t set;
        CPU_ZERO(&set);
        for (const int core : cores)
            CPU_SET(core, &set);
        const bool applied = sched_setaffinity(0, sizeof(set), &set) == 0;
        std::fprintf(stderr, "[android] game thread on %zu fast cores: %s\n", cores.size(), applied ? "yes" : "refused");
        return applied;
    }
}
#endif
