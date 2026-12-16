package com.github.foyuexiaoerbuyu.okhttputils.utils;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 * Pure-Java callback dispatcher. Replaces the Android main-thread Handler
 * used in the original library with a cached thread pool.
 */
public class Platform
{
    private static final Platform PLATFORM = new Platform();

    public static Platform get()
    {
        return PLATFORM;
    }

    public Executor defaultCallbackExecutor()
    {
        return Executors.newCachedThreadPool();
    }

    public void execute(Runnable runnable)
    {
        defaultCallbackExecutor().execute(runnable);
    }
}
