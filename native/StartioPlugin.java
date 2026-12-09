package __PACKAGE__;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import com.getcapacitor.JSObject;
import com.getcapacitor.Plugin;
import com.getcapacitor.PluginCall;
import com.getcapacitor.PluginMethod;
import com.getcapacitor.annotation.CapacitorPlugin;
import com.startapp.sdk.ads.banner.Banner;
import com.startapp.sdk.adsbase.Ad;
import com.startapp.sdk.adsbase.StartAppAd;
import com.startapp.sdk.adsbase.StartAppSDK;
import com.startapp.sdk.adsbase.adlisteners.AdDisplayListener;
import com.startapp.sdk.adsbase.adlisteners.AdEventListener;
import com.startapp.sdk.adsbase.adlisteners.VideoListener;

import java.util.concurrent.atomic.AtomicBoolean;

/** Start.io (StartApp) ads for the Brain Zap game: init, banner, interstitial, rewarded. */
@CapacitorPlugin(name = "Startio")
public class StartioPlugin extends Plugin {

    private Banner banner;

    @PluginMethod
    public void init(final PluginCall call) {
        final String appId = call.getString("appId");
        final boolean testing = Boolean.TRUE.equals(call.getBoolean("testing", false));
        if (appId == null || appId.isEmpty()) {
            call.reject("appId missing");
            return;
        }
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                try {
                    StartAppSDK.setTestAdsEnabled(testing);
                    StartAppSDK.initParams(getContext(), appId)
                            .setReturnAdsEnabled(false)
                            .setCallback(new Runnable() {
                                @Override
                                public void run() {
                                    notifyListeners("ready", new JSObject());
                                }
                            })
                            .init();
                    call.resolve();
                } catch (Throwable t) {
                    call.reject("init failed: " + t.getMessage());
                }
            }
        });
    }

    /** personalized=true means the user allowed personalised ads. */
    @PluginMethod
    public void setConsent(PluginCall call) {
        boolean granted = Boolean.TRUE.equals(call.getBoolean("personalized", false));
        try {
            StartAppSDK.class
                    .getMethod("setUserConsent", Context.class, String.class, long.class, boolean.class)
                    .invoke(null, getContext(), "pas", System.currentTimeMillis(), granted);
        } catch (Throwable ignored) {
            // older/newer SDK without this method: ignore
        }
        call.resolve();
    }

    @PluginMethod
    public void showBanner(final PluginCall call) {
        getActivity().runOnUiThread(new Runnable() {
            @Override
            public void run() {
                if (banner == null) {
                    banner = new Banner(getActivity());
                    FrameLayout.LayoutParams lp = new FrameLayout.LayoutParams(
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT,
                            Gravity.BOTTOM | Gravity.CENTER_HORIZONTAL);
                    ViewGroup root = (ViewGroup) getActivity().findViewById(android.R.id.content);
                    root.addView(banner, lp);
                    banner.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                        @Override
                        public void onLayoutChange(View v, int l, int t, int r, int b,
                                                   int ol, int ot, int or, int ob) {
                            float d = getContext().getResources().getDisplayMetrics().density;
                            JSObject o = new JSObject();
                            o.put("height", Math.round((b - t) / d));
                            notifyListeners("bannerSize", o);
                        }
                    });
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
                final StartAppAd ad = new StartAppAd(getActivity());
                final AtomicBoolean done = new AtomicBoolean(false);
                ad.loadAd(StartAppAd.AdMode.AUTOMATIC, new AdEventListener() {
                    @Override
                    public void onReceiveAd(Ad a) {
                        ad.showAd(new AdDisplayListener() {
                            @Override public void adHidden(Ad x) { finish(call, done, true, false); }
                            @Override public void adDisplayed(Ad x) { }
                            @Override public void adClicked(Ad x) { }
                            @Override public void adNotDisplayed(Ad x) { finish(call, done, false, false); }
                        });
                    }

                    @Override
                    public void onFailedToReceiveAd(Ad a) {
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
                final StartAppAd ad = new StartAppAd(getActivity());
                final AtomicBoolean done = new AtomicBoolean(false);
                final AtomicBoolean earned = new AtomicBoolean(false);
                ad.setVideoListener(new VideoListener() {
                    @Override
                    public void onVideoCompleted() {
                        earned.set(true);
                    }
                });
                ad.loadAd(StartAppAd.AdMode.REWARDED_VIDEO, new AdEventListener() {
                    @Override
                    public void onReceiveAd(Ad a) {
                        ad.showAd(new AdDisplayListener() {
                            @Override public void adHidden(Ad x) { finish(call, done, true, earned.get()); }
                            @Override public void adDisplayed(Ad x) { }
                            @Override public void adClicked(Ad x) { }
                            @Override public void adNotDisplayed(Ad x) { finish(call, done, false, false); }
                        });
                    }

                    @Override
                    public void onFailedToReceiveAd(Ad a) {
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
