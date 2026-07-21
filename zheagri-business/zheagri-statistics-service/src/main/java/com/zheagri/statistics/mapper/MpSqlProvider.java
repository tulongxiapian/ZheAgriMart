package com.zheagri.statistics.mapper;

import java.util.Map;

public class MpSqlProvider
{
    public String sql(Map<String, Object> params)
    {
        Object value = params.get("sql");
        return bind(value == null ? "" : String.valueOf(value));
    }

    private String bind(String sql)
    {
        StringBuilder result = new StringBuilder();
        boolean singleQuote = false;
        boolean doubleQuote = false;
        int index = 0;
        for (int i = 0; i < sql.length(); i++)
        {
            char c = sql.charAt(i);
            if (c == '\'' && !doubleQuote)
            {
                singleQuote = !singleQuote;
                result.append(c);
                continue;
            }
            if (c == '"' && !singleQuote)
            {
                doubleQuote = !doubleQuote;
                result.append(c);
                continue;
            }
            if (c == '?' && !singleQuote && !doubleQuote)
            {
                result.append("#{params[").append(index++).append("]}");
            }
            else
            {
                result.append(c);
            }
        }
        return result.toString();
    }
}
