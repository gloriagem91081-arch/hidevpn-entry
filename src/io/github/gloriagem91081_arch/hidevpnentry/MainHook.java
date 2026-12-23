package io.github.gloriagem91081_arch.hidevpnentry;
import android.app.Activity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {
    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!"com.android.settings".equals(lpparam.packageName)) return;
        XposedHelpers.findAndHookMethod("android.app.Activity", lpparam.classLoader, "onResume", new XC_MethodHook() {
            @Override
            protected void afterHookedMethod(MethodHookParam param) {
                final Activity act = (Activity) param.thisObject;
                final View decor = act.getWindow().getDecorView();
                decor.postDelayed(new Runnable() {
                    @Override public void run() { hideVpnRows(decor); }
                }, 300);
                decor.postDelayed(new Runnable() {
                    @Override public void run() { hideVpnRows(decor); }
                }, 1200);
            }
        });
    }
    private void hideVpnRows(View v) {
        if (v instanceof TextView) {
            CharSequence t = ((TextView) v).getText();
            if (t != null && "VPN".equals(t.toString().trim())) {
                View row = v;
                // climb to a row-sized ancestor
                while (row.getParent() instanceof View) {
                    View parent = (View) row.getParent();
                    if (parent.getHeight() > 0 && parent.getHeight() < 400 && parent.getWidth() > 600) {
                        row = parent;
                    } else break;
                }
                row.setVisibility(View.GONE);
                ViewGroup.LayoutParams lp = row.getLayoutParams();
                if (lp != null) { lp.height = 0; row.setLayoutParams(lp); }
                row.setPadding(0,0,0,0);
            }
        }
        if (v instanceof ViewGroup) {
            ViewGroup g = (ViewGroup) v;
            for (int i = 0; i < g.getChildCount(); i++) hideVpnRows(g.getChildAt(i));
        }
    }
}
