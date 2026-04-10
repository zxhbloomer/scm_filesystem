package com.xinyirun.fs.filemanager.utils;

import com.xinyirun.fs.filemanager.file.HttpResult;
import org.apache.hc.client5.http.classic.methods.HttpGet;
import org.apache.hc.client5.http.classic.methods.HttpPost;
import org.apache.hc.client5.http.config.RequestConfig;
import org.apache.hc.client5.http.entity.UrlEncodedFormEntity;
import org.apache.hc.client5.http.entity.mime.FileBody;
import org.apache.hc.client5.http.entity.mime.HttpMultipartMode;
import org.apache.hc.client5.http.entity.mime.MultipartEntityBuilder;
import org.apache.hc.client5.http.entity.mime.StringBody;
import org.apache.hc.client5.http.impl.classic.CloseableHttpClient;
import org.apache.hc.client5.http.impl.classic.CloseableHttpResponse;
import org.apache.hc.client5.http.impl.classic.HttpClientBuilder;
import org.apache.hc.client5.http.impl.classic.HttpClients;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManager;
import org.apache.hc.client5.http.impl.io.PoolingHttpClientConnectionManagerBuilder;
import org.apache.hc.client5.http.ssl.NoopHostnameVerifier;
import org.apache.hc.client5.http.ssl.SSLConnectionSocketFactory;
import org.apache.hc.core5.http.ContentType;
import org.apache.hc.core5.http.HttpEntity;
import org.apache.hc.core5.http.NameValuePair;
import org.apache.hc.core5.http.io.entity.ByteArrayEntity;
import org.apache.hc.core5.http.io.entity.EntityUtils;
import org.apache.hc.core5.http.io.entity.StringEntity;
import org.apache.hc.core5.http.message.BasicNameValuePair;
import org.apache.hc.core5.http.ParseException;
import org.apache.hc.core5.util.Timeout;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.*;
import java.security.cert.CertificateException;
import java.security.cert.X509Certificate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;


public class HttpHelper {
    private static Logger logger = LoggerFactory.getLogger(HttpHelper.class);
    private static final String DEFAULT_CHARSET = "UTF-8";
    private static final int DEFAULT_SOCKET_TIMEOUT = 5000;
    private static final int DEFAULT_RETRY_TIMES = 0;

    public static CloseableHttpClient createHttpClient() {
        return createHttpClient(DEFAULT_RETRY_TIMES, DEFAULT_SOCKET_TIMEOUT);
    }

    public static CloseableHttpClient createHttpClient(int socketTimeout) {
        return createHttpClient(DEFAULT_RETRY_TIMES, socketTimeout);
    }

    public static CloseableHttpClient createHttpClient(int retryTimes, int socketTimeout) {
        RequestConfig defaultRequestConfig = RequestConfig.custom()
                .setConnectTimeout(Timeout.ofMilliseconds(5000))
                .setConnectionRequestTimeout(Timeout.ofMilliseconds(1000))
                .setResponseTimeout(Timeout.ofMilliseconds(socketTimeout >= 0 ? socketTimeout : DEFAULT_SOCKET_TIMEOUT))
                .build();

        enableSSL();

        PoolingHttpClientConnectionManager connectionManager = PoolingHttpClientConnectionManagerBuilder.create()
                .setSSLSocketFactory(socketFactory)
                .build();

        HttpClientBuilder httpClientBuilder = HttpClients.custom()
                .setConnectionManager(connectionManager)
                .setDefaultRequestConfig(defaultRequestConfig);

        return httpClientBuilder.build();
    }

    public static HttpResult executeGet(String url, String charset, int socketTimeout) throws IOException, ParseException {
        CloseableHttpClient httpClient = createHttpClient(socketTimeout);
        return executeGet(httpClient, url, null, null, charset, true);
    }

    public static String executeGetString(String url, String charset, int socketTimeout) throws IOException, ParseException {
        CloseableHttpClient httpClient = createHttpClient(socketTimeout);
        return executeGetString(httpClient, url, null, null, charset, true);
    }

    public static HttpResult executeGet(CloseableHttpClient httpClient, String url, String referer, String cookie, String charset, boolean closeHttpClient) throws IOException, ParseException {
        CloseableHttpResponse httpResponse = null;
        try {
            charset = getCharset(charset);
            httpResponse = executeGetResponse(httpClient, url, referer, cookie);
            int statusCode = httpResponse.getCode();
            String content = getResult(httpResponse, charset);
            return new HttpResult(statusCode, content);
        } finally {
            closeQuietly(httpResponse);
            if (closeHttpClient) closeQuietly(httpClient);
        }
    }

    public static CloseableHttpResponse executeGetResponse(CloseableHttpClient httpClient, String url, String referer, String cookie) throws IOException, ParseException {
        if (httpClient == null) httpClient = createHttpClient();
        HttpGet get = new HttpGet(url);
        if (cookie != null && !cookie.isEmpty()) get.setHeader("Cookie", cookie);
        if (referer != null && !referer.isEmpty()) get.setHeader("referer", referer);
        return httpClient.execute(get);
    }

    public static String executeGetString(CloseableHttpClient httpClient, String url, String referer, String cookie, String charset, boolean closeHttpClient) throws IOException, ParseException {
        CloseableHttpResponse httpResponse = null;
        try {
            charset = getCharset(charset);
            httpResponse = executeGetResponse(httpClient, url, referer, cookie);
            return getResult(httpResponse, charset);
        } finally {
            closeQuietly(httpResponse);
            if (closeHttpClient) closeQuietly(httpClient);
        }
    }

    public static HttpResult executePost(String url, Object paramsObj, String charset, int socketTimeout) throws IOException, ParseException {
        CloseableHttpClient httpClient = createHttpClient(socketTimeout);
        return executePost(httpClient, url, paramsObj, null, null, charset, true);
    }

    public static String executePostString(String url, Object paramsObj, String charset, int socketTimeout) throws IOException, ParseException {
        CloseableHttpClient httpClient = createHttpClient(socketTimeout);
        return executePostString(httpClient, url, paramsObj, null, null, charset, true);
    }

    public static HttpResult executePost(CloseableHttpClient httpClient, String url, Object paramsObj, String referer, String cookie, String charset, boolean closeHttpClient) throws IOException, ParseException {
        CloseableHttpResponse httpResponse = null;
        try {
            charset = getCharset(charset);
            httpResponse = executePostResponse(httpClient, url, paramsObj, referer, cookie, charset);
            int statusCode = httpResponse.getCode();
            String content = getResult(httpResponse, charset);
            return new HttpResult(statusCode, content);
        } finally {
            closeQuietly(httpResponse);
            if (closeHttpClient) closeQuietly(httpClient);
        }
    }

    public static String executePostString(CloseableHttpClient httpClient, String url, Object paramsObj, String referer, String cookie, String charset, boolean closeHttpClient) throws IOException, ParseException {
        CloseableHttpResponse httpResponse = null;
        try {
            charset = getCharset(charset);
            httpResponse = executePostResponse(httpClient, url, paramsObj, referer, cookie, charset);
            return getResult(httpResponse, charset);
        } finally {
            closeQuietly(httpResponse);
            if (closeHttpClient) closeQuietly(httpClient);
        }
    }

    private static CloseableHttpResponse executePostResponse(CloseableHttpClient httpClient, String url, Object paramsObj, String referer, String cookie, String charset) throws IOException, ParseException {
        if (httpClient == null) httpClient = createHttpClient();
        HttpPost post = new HttpPost(url);
        if (cookie != null && !cookie.isEmpty()) post.setHeader("Cookie", cookie);
        if (referer != null && !referer.isEmpty()) post.setHeader("referer", referer);
        HttpEntity httpEntity = getEntity(paramsObj, charset);
        if (httpEntity != null) post.setEntity(httpEntity);
        return httpClient.execute(post);
    }

    public static HttpResult executeUploadFile(CloseableHttpClient httpClient,
            String remoteFileUrl, String localFilePath, String appid,
            String username, String groupid, boolean closeHttpClient, String charset) throws IOException, ParseException {
        CloseableHttpResponse httpResponse = null;
        try {
            if (httpClient == null) httpClient = createHttpClient();
            File localFile = new File(localFilePath);
            FileBody fileBody = new FileBody(localFile);
            StringBody sbAppid = new StringBody(appid, ContentType.TEXT_PLAIN);
            StringBody sbUsername = new StringBody(username, ContentType.TEXT_PLAIN);
            StringBody sbGroupid = new StringBody(groupid, ContentType.TEXT_PLAIN);

            HttpEntity reqEntity = MultipartEntityBuilder.create()
                    .setMode(HttpMultipartMode.LEGACY)
                    .addPart("uploadFile", fileBody)
                    .addPart("appid", sbAppid)
                    .addPart("username", sbUsername)
                    .addPart("groupid", sbGroupid)
                    .setCharset(java.nio.charset.Charset.forName("UTF-8"))
                    .build();

            HttpPost httpPost = new HttpPost(remoteFileUrl);
            httpPost.setEntity(reqEntity);
            httpResponse = httpClient.execute(httpPost);
            int statusCode = httpResponse.getCode();
            String content = getResult(httpResponse, charset);
            return new HttpResult(statusCode, content);
        } finally {
            closeQuietly(httpResponse);
            if (closeHttpClient) closeQuietly(httpClient);
        }
    }

    public static HttpResult executeUploadFileStream(CloseableHttpClient httpClient, String remoteFileUrl, String localFilePath, String charset, boolean closeHttpClient) throws IOException, ParseException {
        CloseableHttpResponse httpResponse = null;
        FileInputStream fis = null;
        ByteArrayOutputStream baos = null;
        try {
            if (httpClient == null) httpClient = createHttpClient();
            File localFile = new File(localFilePath);
            fis = new FileInputStream(localFile);
            byte[] tmpBytes = new byte[1024];
            baos = new ByteArrayOutputStream();
            int len;
            while ((len = fis.read(tmpBytes, 0, 1024)) != -1) {
                baos.write(tmpBytes, 0, len);
            }
            byte[] resultBytes = baos.toByteArray();
            ByteArrayEntity byteArrayEntity = new ByteArrayEntity(resultBytes, ContentType.APPLICATION_OCTET_STREAM);
            HttpPost httpPost = new HttpPost(remoteFileUrl);
            httpPost.setEntity(byteArrayEntity);
            httpResponse = httpClient.execute(httpPost);
            int statusCode = httpResponse.getCode();
            String content = getResult(httpResponse, charset);
            return new HttpResult(statusCode, content);
        } finally {
            closeQuietly(baos);
            closeQuietly(fis);
            closeQuietly(httpResponse);
            if (closeHttpClient) closeQuietly(httpClient);
        }
    }

    public static boolean executeDownloadFile(CloseableHttpClient httpClient, String remoteFileUrl, String localFilePath, String charset, boolean closeHttpClient) throws IOException, ParseException {
        CloseableHttpResponse response = null;
        InputStream in = null;
        FileOutputStream fout = null;
        try {
            HttpGet httpget = new HttpGet(remoteFileUrl);
            response = httpClient.execute(httpget);
            HttpEntity entity = response.getEntity();
            if (entity == null) return false;
            in = entity.getContent();
            File file = new File(localFilePath);
            fout = new FileOutputStream(file);
            int l;
            byte[] tmp = new byte[1024];
            while ((l = in.read(tmp)) != -1) {
                fout.write(tmp, 0, l);
            }
            fout.flush();
            EntityUtils.consume(entity);
            return true;
        } finally {
            closeQuietly(fout);
            closeQuietly(response);
            if (closeHttpClient) closeQuietly(httpClient);
        }
    }

    private static HttpEntity getEntity(Object paramsObj, String charset) throws UnsupportedEncodingException {
        if (paramsObj == null) {
            logger.info("当前未传入参数信息，无法生成HttpEntity");
            return null;
        }
        if (paramsObj instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, String> paramsMap = (Map<String, String>) paramsObj;
            List<NameValuePair> list = getNameValuePairs(paramsMap);
            return new UrlEncodedFormEntity(list, java.nio.charset.Charset.forName(charset));
        } else if (paramsObj instanceof String) {
            String paramsStr = (String) paramsObj;
            ContentType contentType;
            if (paramsStr.startsWith("{")) {
                contentType = ContentType.APPLICATION_JSON;
            } else if (paramsStr.startsWith("<")) {
                contentType = ContentType.APPLICATION_XML;
            } else {
                contentType = ContentType.APPLICATION_FORM_URLENCODED;
            }
            return new StringEntity(paramsStr, contentType);
        } else {
            logger.info("当前传入参数不能识别类型，无法生成HttpEntity");
        }
        return null;
    }

    private static String getResult(CloseableHttpResponse httpResponse, String charset) throws IOException, ParseException {
        if (httpResponse == null) return null;
        HttpEntity entity = httpResponse.getEntity();
        if (entity == null) return null;
        String result = EntityUtils.toString(entity, charset);
        EntityUtils.consume(entity);
        return result;
    }

    private static String getCharset(String charset) {
        return charset == null ? DEFAULT_CHARSET : charset;
    }

    private static List<NameValuePair> getNameValuePairs(Map<String, String> paramsMap) {
        List<NameValuePair> list = new ArrayList<>();
        if (paramsMap == null || paramsMap.isEmpty()) return list;
        for (Entry<String, String> entry : paramsMap.entrySet()) {
            list.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
        }
        return list;
    }

    private static void enableSSL() {
        try {
            SSLContext context = SSLContext.getInstance("TLS");
            context.init(null, new TrustManager[]{manager}, null);
            socketFactory = new SSLConnectionSocketFactory(context, NoopHostnameVerifier.INSTANCE);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static SSLConnectionSocketFactory socketFactory;

    private static void closeQuietly(Closeable c) {
        if (c != null) { try { c.close(); } catch (Exception ignored) {} }
    }

    private static TrustManager manager = new X509TrustManager() {
        @Override public X509Certificate[] getAcceptedIssuers() { return null; }
        @Override public void checkServerTrusted(X509Certificate[] chain, String authType) throws CertificateException {}
        @Override public void checkClientTrusted(X509Certificate[] chain, String authType) throws CertificateException {}
    };
}
