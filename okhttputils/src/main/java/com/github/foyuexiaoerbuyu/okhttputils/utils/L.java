package com.github.foyuexiaoerbuyu.okhttputils.utils;

/**
 * Minimal logger backed by System.err.
 */
public class L
{
    private static boolean debug = false;

    public static void setDebug(boolean debug)
    {
        L.debug = debug;
    }

    public static void e(String msg)
    {
        if (debug)
        {
            System.err.println("OkHttp: " + msg);
        }
    }
}
