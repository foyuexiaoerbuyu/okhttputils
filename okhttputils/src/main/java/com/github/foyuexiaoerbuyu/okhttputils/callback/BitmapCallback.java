package com.github.foyuexiaoerbuyu.okhttputils.callback;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;

import java.io.IOException;

import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Created by zhy on 15/12/14.
 */
public abstract class BitmapCallback extends Callback<Bitmap>
{
    @Override
    public Bitmap parseNetworkResponse(Response response , int id) throws Exception
    {
        ResponseBody body = response.body();
        if (body == null)
        {
            throw new IOException("response body is null");
        }
        return BitmapFactory.decodeStream(body.byteStream());
    }

}
