package xyz.hellocraft.login_simulation.activity;

import static xyz.hellocraft.login_simulation.data.Constant.INTENT_EXTRA_KEY_TENCENT_LOGIN;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

import com.github.haocen2004.login_simulation.databinding.ActivityTencentLoginBinding;

import java.net.MalformedURLException;
import java.net.URL;

import xyz.hellocraft.login_simulation.data.dialog.ButtonData;
import xyz.hellocraft.login_simulation.data.dialog.DialogData;
import xyz.hellocraft.login_simulation.data.dialog.DialogLiveData;
import xyz.hellocraft.login_simulation.utils.Tools;

public class TencentLoginActivity extends BaseActivity {

    private ActivityTencentLoginBinding binding;
    private WebView webView;
    private String uin;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTencentLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        webView = new WebView(this);
        binding.getRoot().addView(webView, ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT);

        WebSettings webSettings = webView.getSettings();

        webSettings.setJavaScriptEnabled(true);

        webSettings.setCacheMode(WebSettings.LOAD_NO_CACHE);

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onLoadResource(WebView view, String url) {
                super.onLoadResource(view, url);
                if (isFinishing() || isDestroyed() || url == null) return;

                if (url.contains("uin=")) {
                    try {
                        URL url1 = new URL(url);
                        String query = url1.getQuery();
                        if (query == null) return;
                        for (String s : query.split("&")) {
                            if (s.contains("uin")) {
                                try {
                                    String tempUin = s.split("=")[1];
                                    tempUin = tempUin.trim();
                                    if (tempUin.matches("^[1-9][0-9]{4,10}$")) {
                                        uin = tempUin;
                                    }
                                } catch (ArrayIndexOutOfBoundsException ignore) {
                                    uin = "get uin err";
                                    // get uin failed
                                }
                            }
                        }
                    } catch (MalformedURLException ignored) {
                        // A malformed subresource must not terminate the login screen.
                    }
                }
                if (url.contains("auth://")) {
                    if (!url.contains("access_token")) {
                        if (url.contains("progress/0")) {
                            DialogData dialogData = new DialogData("登录失败", "code: progress/0\n可能是账号被腾讯风控阻止登陆");
                            dialogData.setPositiveButtonData(new ButtonData("我已知晓"));
                            DialogLiveData.getINSTANCE().addNewDialog(dialogData);
                            setResult(RESULT_CANCELED);
                            finish();
                        }
                        return; // auth://progress/0
                    }
                    url = url.replace("auth://", "https://");
                    Intent intent = new Intent();
                    intent.putExtra(INTENT_EXTRA_KEY_TENCENT_LOGIN, url);
                    intent.putExtra("tencent.login.uin", uin);
                    setResult(RESULT_OK, intent);
                    finish();
                }
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                if (isFinishing() || isDestroyed() || url == null) return;
                if (url.contains("imgcache.qq.com")) {
                    Intent intent = new Intent();
                    intent.putExtra(INTENT_EXTRA_KEY_TENCENT_LOGIN, url);
                    setResult(RESULT_OK, intent);
                    finish();
                }
            }
        });

        webView.loadUrl("https://xui.ptlogin2.qq.com/cgi-bin/xlogin?appid=716027609&pt_3rd_aid=1105553399&daid=381&pt_skey_valid=0&style=35&s_url=http%3A%2F%2Fconnect.qq.com&refer_cgi=m_authorize&ucheck=1&fall_to_wv=1&status_os=13.3.1&redirect_uri=auth%3A%2F%2Fwww.qq.com&client_id=1105553399&response_type=token&scope=get_user_info%2Cget_simple_userinfo%2Cadd_t&sdkp=i&sdkv=3.3.8_lite&state=test&status_machine=iPhone9%2C1&switch=1&traceid=" + Tools.genRandomString(48) + "_" + System.currentTimeMillis());

    }

    @Override
    protected void onDestroy() {
        if (webView != null) {
            binding.getRoot().removeView(webView);
            webView.stopLoading();
            webView.setWebViewClient(null);
            webView.destroy();
            webView = null;
        }
        super.onDestroy();
    }
}
