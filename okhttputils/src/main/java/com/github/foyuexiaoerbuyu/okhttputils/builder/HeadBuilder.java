package com.github.foyuexiaoerbuyu.okhttputils.builder;

import com.github.foyuexiaoerbuyu.okhttputils.OkHttpUtils;
import com.github.foyuexiaoerbuyu.okhttputils.request.OtherRequest;
import com.github.foyuexiaoerbuyu.okhttputils.request.RequestCall;

/**
 * Created by zhy on 16/3/2.
 */
public class HeadBuilder extends GetBuilder
{
    @Override
    public RequestCall build()
    {
        return new OtherRequest(null, null, OkHttpUtils.METHOD.HEAD, url, tag, params, headers,id).build();
    }
}
