package com.github.foyuexiaoerbuyu.okhttputils.callback;

import java.io.IOException;

import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Created by zhy on 15/12/14.
 */
public abstract class StringCallback extends Callback<String>
{
    @Override
    public String parseNetworkResponse(Response response, int id) throws IOException
    {
        ResponseBody body = response.body();
        if (body == null)
        {
            throw new IOException("response body is null");
        }
        return body.string();
    }
}
