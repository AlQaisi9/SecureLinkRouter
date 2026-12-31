package io.github.alqaisi9.securelinkrouter.ui.chooser;
import android.app.*;
import android.content.pm.*;
import android.content.res.Configuration;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.graphics.*;
import android.graphics.drawable.*;
import io.github.alqaisi9.securelinkrouter.*;

public final class Choice extends Activity {
 private ResultReceiver answer;
 private String pkg;
 private int ink,surface,subtle;
 private int dp(int d){return Math.round(d*getResources().getDisplayMetrics().density);}
 private GradientDrawable bg(int color,int radius){
  GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));return d;
 }
 private TextView text(String s,int size,int color){
  TextView v=new TextView(this);v.setText(s);v.setTextSize(size);v.setTextColor(color);
  v.setGravity(Gravity.CENTER);v.setTypeface(Typeface.create("sans-serif-medium",0));return v;
 }
 private void action(View v,int which){
  v.setFilterTouchesWhenObscured(true);
  v.setBackground(new RippleDrawable(android.content.res.ColorStateList.valueOf(0x26888888),null,bg(Color.WHITE,20)));
  v.setOnClickListener(x->choose(which));
 }
 @Override protected void onCreate(Bundle state){
  super.onCreate(state);
  Window w=getWindow();w.addFlags(WindowManager.LayoutParams.FLAG_SECURE);
  try{
   answer=getIntent().getParcelableExtra("answer",ResultReceiver.class);
   pkg=getIntent().getStringExtra("package");
   if(answer==null || pkg==null){finish();return;}
   int mode=getIntent().getIntExtra("mode",0);
   // Compatibility with a previous hook still resident after an APK upgrade.
   if(!Destinations.accepts(this,pkg) || Mode.read(getPackageManager())==Mode.OFF){choose(1);return;}
   if(mode==Mode.AUTO){choose(2);return;}
   if(mode!=Mode.ASK){finish();return;}
   PackageManager pm=getPackageManager();
   ApplicationInfo app=pm.getApplicationInfo(pkg,0);
   boolean dark=(getResources().getConfiguration().uiMode&48)==Configuration.UI_MODE_NIGHT_YES;
   surface=dark?0xff252528:0xfffafafa;ink=dark?0xfff5f5f7:0xff17171a;
   subtle=dark?0xffbdbdc4:0xff606069;
   LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
   box.setGravity(Gravity.CENTER_HORIZONTAL);box.setBackground(bg(surface,30));
   box.setPadding(dp(16),dp(12),dp(16),dp(14));
   View handle=new View(this);handle.setBackground(bg(0x55909096,3));box.addView(handle,dp(38),dp(4));
   TextView title=text("Open with",21,ink);title.setPadding(0,dp(14),0,dp(4));box.addView(title);
   TextView name=text(app.loadLabel(pm).toString(),15,subtle);name.setMaxLines(2);box.addView(name);
   if(getIntent().getBooleanExtra("locked",false))
    box.addView(text("Secure Folder requires unlocking",14,subtle));
   LinearLayout options=new LinearLayout(this);options.setPadding(0,dp(10),0,dp(8));box.addView(options,-1,-2);
   for(int i=1;i<=2;i++){
    LinearLayout tile=new LinearLayout(this);tile.setOrientation(LinearLayout.VERTICAL);tile.setGravity(Gravity.CENTER);
    tile.setPadding(0,dp(12),0,dp(12));action(tile,i);
    FrameLayout icon=new FrameLayout(this);
    ImageView image=new ImageView(this);image.setImageDrawable(app.loadIcon(pm));
    icon.addView(image,new FrameLayout.LayoutParams(dp(54),dp(54),Gravity.CENTER));
    if(i==2){
     ImageView badge=new ImageView(this);badge.setImageResource(android.R.drawable.ic_lock_lock);
     badge.setColorFilter(Color.WHITE);badge.setBackground(bg(0xff2766d9,12));badge.setPadding(dp(3),dp(3),dp(3),dp(3));
     icon.addView(badge,new FrameLayout.LayoutParams(dp(23),dp(23),Gravity.BOTTOM|Gravity.END));
    }
    tile.addView(icon,dp(66),dp(62));
    TextView label=text(i==1?"Main profile":"Secure Folder",15,ink);label.setPadding(0,dp(6),0,0);tile.addView(label);
    options.addView(tile,new LinearLayout.LayoutParams(0,-1,1));
   }
   ScrollView scroller=new ScrollView(this);scroller.addView(box);
   setContentView(scroller);setFinishOnTouchOutside(true);
   w.setGravity(Gravity.BOTTOM|Gravity.CENTER_HORIZONTAL);
   WindowManager.LayoutParams lp=w.getAttributes();lp.y=dp(10);w.setAttributes(lp);
   w.setDimAmount(0.38f);w.setLayout(Math.min(dp(520),getResources().getDisplayMetrics().widthPixels-dp(20)),-2);
  }catch(Exception e){finish();}
 }
 private void choose(int which){
  if(answer!=null && (which==1 || (which==2 && Destinations.accepts(this,pkg) &&
      Mode.read(getPackageManager())!=Mode.OFF)))answer.send(which,null);
  answer=null;
  finish();
 }
}
