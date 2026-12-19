package com.fongmi.android.tv.utils;

import org.junit.Test;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;

import static org.junit.Assert.assertEquals;

public class LocalFileUrlTest {
    @Test
    public void keepsPlusSignsWhenLocalServerDecodesDirectoryAndFileNames() {
        String url = "file://目录+1/02 + 本地.json";
        String escaped = UrlUtil.escapeFilePathPlus(url);
        assertEquals("file://目录%2B1/02 %2B 本地.json", escaped);
        assertEquals(url, URLDecoder.decode(escaped, StandardCharsets.UTF_8));
    }

    @Test
    public void preservesEscapesQueryAndFragment() {
        String url = "file://a%2Bb/c+d.json?value=x+y#p+q";
        String escaped = UrlUtil.escapeFilePathPlus(url);
        assertEquals("file://a%2Bb/c%2Bd.json?value=x+y#p+q", escaped);
        assertEquals(escaped, UrlUtil.escapeFilePathPlus(escaped));
        assertEquals("file://config.json#p+q", UrlUtil.escapeFilePathPlus("file://config.json#p+q"));
    }
}
