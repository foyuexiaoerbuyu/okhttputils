package com.github.foyuexiaoerbuyu.okhttputils.builder;

import com.github.foyuexiaoerbuyu.okhttputils.request.GetRequest;
import com.github.foyuexiaoerbuyu.okhttputils.request.RequestCall;

import java.util.LinkedHashMap;
import java.util.Map;

import okhttp3.HttpUrl;

/**
 * Created by zhy on 15/12/14.
 */
public class GetBuilder extends OkHttpRequestBuilder<GetBuilder> implements HasParamsable
{
    @Override
    public RequestCall build()
    {
        if (params != null)
        {
            url = appendParams(url, params);
        }

        return new GetRequest(url, tag, params, headers, id).build();
    }

    protected String appendParams(String url, Map<String, String> params)
    {
        if (url == null || params == null || params.isEmpty())
        {
            return url;
        }
        HttpUrl parsed = HttpUrl.parse(url);
        if (parsed == null)
        {
            return url;
        }
        HttpUrl.Builder builder = parsed.newBuilder();
        for (Map.Entry<String, String> entry : params.entrySet())
        {
            builder.addQueryParameter(entry.getKey(), entry.getValue());
        }
        return builder.build().toString();
    }


    @Override
    public GetBuilder params(Map<String, String> params)
    {
        this.params = params;
        return this;
    }

    @Override
    public GetBuilder addParams(String key, String val)
    {
        if (this.params == null)
        {
            params = new LinkedHashMap<>();
        }
        params.put(key, val);
        return this;
    }


}
