package __PACKAGE__;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.unity3d.ads.IUnityAdsInitializationListener;
import com.unity3d.ads.IUnityAdsLoadListener;
import com.unity3d.ads.IUnityAdsShowListener;
import com.unity3d.ads.UnityAds;
import com.unity3d.ads.UnityAdsShowOptions;
import com.unity3d.ads.metadata.MetaData;
import com.unity3d.services.banners.BannerErrorInfo;
import com.unity3d.services.banners.BannerView;
import com.unity3d.services.banners.UnityBannerSize;

import java.util.concurrent.atomic.AtomicBoolean;

/** Unity Ads for the Brain Zap game: init, banner, interstitial, rewarded. */
@CapacitorPlugin(name = "UnityAds")
public class StartioPlugin extends Plugin {

    private static final String BANNER_ID = "BP_Banner_Android";
    private static final String INTERSTITIAL_ID = "BP_Interstitial_Android";
    private static final String REWARDED_ID = "BP_Rewarded_Android";

    private BannerView banner;

    @PluginMethod
    public void init(final PluginCall call) {
        final String gameId = call.getString("appId", "800526164");
        final boolean testing = Boolean.TRUE.equals(call.getBoolean("testing", false));
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    UnityAds.initialize(getContext().getApplicationContext(), gameId, testing, new IUnityAdsInitializationListener() {
                        @Override
                        public void onInitializationComplete() {
                            notifyListeners("ready", new JSObject());
                        }

                        @Override
                        public void onInitializationFailed(UnityAds.UnityAdsInitializationError error, String message) {
                        }
                    });
                    call.resolve();
                } catch (Throwable t) {
                    call.reject("init failed: " + t.getMessage());
                }
            }
        });
    }

    @PluginMethod
    public void setConsent(PluginCall call) {
        boolean granted = Boolean.TRUE.equals(call.getBoolean("personalized", false));
        try {
            MetaData gdprMetaData = new MetaData(getContext());
            gdprMetaData.set("gdpr.consent", granted);
            gdprMetaData.commit();
        } catch (Throwable ignored) {
        }
        call.resolve();
    }

    @PluginMethod
    public void showBanner(final PluginCall call) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (banner == null) {
                    banner = new BannerView(getActivity(), BANNER_ID, new UnityBannerSize(320, 50));
                    banner.setListener(new BannerView.IListener() {
                        @Override
                        public void onBannerLoaded(BannerView bannerAdView) {
                            float d = getContext().getResources().getDisplayMetrics().density;
                            int h = bannerAdView.getHeight() > 0 ? Math.round(bannerAdView.getHeight() / d) : 50;
                            JSObject o = new JSObject();
                            o.put("height", h);
                            notifyListeners("bannerSize", o);
                        }

                        @Override public void onBannerShown(BannerView bannerAdView) { }
                        @Override public void onBannerClick(BannerView bannerAdView) { }
                        @Override public void onBannerFailedToLoad(BannerView bannerAdView, BannerErrorInfo errorInfo) { }
                        @Override public void onBannerLeftApplication(BannerView bannerAdView) { }
                    });
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                    ViewGroup root = (ViewGroup) getActivity().findViewById(android.R.id.content);
                    root.addView(banner, lp);
                    banner.load();
                }
                banner.setVisibility(View.VISIBLE);
                call.resolve();
            }
        });
    }

    @PluginMethod
    public void hideBanner(final PluginCall call) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (banner != null) {
                    banner.destroy();
                    ViewGroup parent = (ViewGroup) banner.getParent();
                    if (parent != null) parent.removeView(banner);
                    banner = null;
                }
                JSObject o = new JSObject();
                o.put("height", 0);
                notifyListeners("bannerSize", o);
                call.resolve();
            }
        });
    }

    @PluginMethod
    public void showInterstitial(final PluginCall call) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                final AtomicBoolean done = new AtomicBoolean(false);
                UnityAds.load(INTERSTITIAL_ID, new IUnityAdsLoadListener() {
                    @Override
                    public void onUnityAdsAdLoaded(String placementId) {
                        UnityAds.show(getActivity(), placementId, new UnityAdsShowOptions(), new IUnityAdsShowListener() {
                            @Override public void onUnityAdsShowFailure(String p, UnityAds.UnityAdsShowError e, String m) { finish(call, done, false, false); }
                            @Override public void onUnityAdsShowStart(String p) { }
                            @Override public void onUnityAdsShowClick(String p) { }
                            @Override public void onUnityAdsShowComplete(String p, UnityAds.UnityAdsShowCompletionState s) { finish(call, done, true, false); }
                        });
                    }

                    @Override
                    public void onUnityAdsFailedToLoad(String placementId, UnityAds.UnityAdsLoadError error, String message) {
                        finish(call, done, false, false);
                    }
                });
            }
        });
    }

    @PluginMethod
    public void showRewarded(final PluginCall call) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                final AtomicBoolean done = new AtomicBoolean(false);
                UnityAds.load(REWARDED_ID, new IUnityAdsLoadListener() {
                    @Override
                    public void onUnityAdsAdLoaded(String placementId) {
                        UnityAds.show(getActivity(), placementId, new UnityAdsShowOptions(), new IUnityAdsShowListener() {
                            @Override public void onUnityAdsShowFailure(String p, UnityAds.UnityAdsShowError e, String m) { finish(call, done, false, false); }
                            @Override public void onUnityAdsShowStart(String p) { }
                            @Override public void onUnityAdsShowClick(String p) { }
                            @Override
                            public void onUnityAdsShowComplete(String p, UnityAds.UnityAdsShowCompletionState state) {
                                boolean earned = state == UnityAds.UnityAdsShowCompletionState.COMPLETED;
                                finish(call, done, true, earned);
                            }
                        });
                    }

                    @Override
                    public void onUnityAdsFailedToLoad(String placementId, UnityAds.UnityAdsLoadError error, String message) {
                        JSObject o = new JSObject();
                        o.put("rewarded", false);
                        o.put("error", "load");
                        if (done.compareAndSet(false, true)) call.resolve(o);
                    }
                });
            }
        });
    }

    private void finish(PluginCall call, AtomicBoolean done, boolean shown, boolean rewarded) {
        if (!done.compareAndSet(false, true)) return;
        JSObject o = new JSObject();
        o.put("shown", shown);
        o.put("rewarded", rewarded);
        call.resolve(o);
    }
}
