package io.github.alqaisi9.securelinkrouter.ui.preferences;

import android.app.Activity;
import android.content.*;
import android.content.res.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.os.Bundle;
import android.view.*;
import android.widget.*;
import io.github.alqaisi9.securelinkrouter.*;

public final class Settings extends Activity {
 private int bg,panel,ink,muted,blue,line;
 private boolean dark;
 private LinearLayout body,targets;
 private TextView count,hint;
 private final RadioButton[] modes=new RadioButton[3];
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private TextView text(String value,int size,int color,boolean medium){
  TextView t=new TextView(this);
  t.setText(value);t.setTextSize(size);t.setTextColor(color);
  if(medium)t.setTypeface(Typeface.create("sans-serif-medium",0));
  return t;
 }
 private LinearLayout group(String title){
  TextView heading=text(title,14,muted,true);
  heading.setPadding(dp(18),dp(22),0,dp(9));body.addView(heading);
  LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
  GradientDrawable g=new GradientDrawable();g.setCornerRadius(dp(25));g.setColor(panel);
  box.setBackground(g);box.setClipToOutline(true);body.addView(box,-1,-2);
  return box;
 }
 private void divider(LinearLayout box){
  View rule=new View(this);rule.setBackgroundColor(line);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,1);lp.setMarginStart(dp(56));lp.setMarginEnd(dp(18));box.addView(rule,lp);
 }
 private void refresh(){
  int selected=Mode.read(getPackageManager());
  for(int i=0;i<3;i++){
   modes[i].setChecked(i==selected);
   modes[i].setTextColor(i==selected?blue:ink);
  }
  targets.setEnabled(selected!=Mode.OFF);targets.setAlpha(selected==Mode.OFF?0.45f:1);
  int n=Destinations.selected(this).size();
  boolean filtered=Destinations.filtered(getPackageManager());
  hint.setVisibility(selected==Mode.OFF?View.GONE:View.VISIBLE);
  count.setText(selected==Mode.OFF?"Unavailable while off":!filtered?"All eligible apps":n+(n==1?" app selected":" apps selected"));
 }
 @Override protected void onCreate(Bundle state){
  super.onCreate(state);
  dark=(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
  bg=dark?0xff000000:0xfff2f2f6;panel=dark?0xff171719:0xffffffff;
  ink=dark?0xfff7f7fa:0xff111114;muted=dark?0xffaeafb6:0xff62636b;
  blue=dark?0xff90baff:0xff125ac9;line=dark?0xff343438:0xffe9e9ed;
  FrameLayout root=new FrameLayout(this);root.setBackgroundColor(bg);
  ScrollView scroll=new ScrollView(this);root.addView(scroll,-1,-1);
  body=new LinearLayout(this);body.setOrientation(LinearLayout.VERTICAL);
  body.setPadding(dp(12),0,dp(12),dp(32));scroll.addView(body);
  TextView large=text("Secure Link Router",32,ink,true);
  large.setGravity(Gravity.CENTER);large.setMinimumHeight(dp(168));large.setPadding(dp(8),dp(16),dp(8),dp(8));
  body.addView(large,-1,-2);
  TextView small=text("Secure Link Router",20,ink,true);
  small.setGravity(Gravity.CENTER_VERTICAL);small.setPadding(dp(23),0,0,0);small.setBackgroundColor(bg);
  root.addView(small,-1,dp(54));small.setAlpha(0);small.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
  scroll.setOnScrollChangeListener((v,x,y,ox,oy)->{
   float portion=Math.min(1f,Math.max(0f,(y-dp(34))/(float)dp(74)));
   large.setAlpha(1-portion);small.setAlpha(portion);
  });
  root.setOnApplyWindowInsetsListener((v,i)->{
   Insets bar=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.displayCutout());
   root.setPadding(bar.left,bar.top,bar.right,bar.bottom);return i;});
  LinearLayout box=group("Open links in");
  String[] labels={"Off","Ask every time","Prefer Secure Folder"};
  for(int id:new int[]{Mode.AUTO,Mode.ASK,Mode.OFF}){
   if(id!=Mode.AUTO)divider(box);
   RadioButton b=modes[id]=new RadioButton(this);b.setText(labels[id]);b.setTextSize(17);
   b.setMinHeight(dp(60));b.setPaddingRelative(dp(10),dp(10),dp(10),dp(10));
   b.setButtonTintList(new ColorStateList(new int[][]{{android.R.attr.state_checked},{}},new int[]{blue,muted}));
   b.setFilterTouchesWhenObscured(true);
   b.setOnClickListener(v->{Mode.write(getPackageManager(),id);refresh();});
   LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.setMarginStart(dp(12));box.addView(b,lp);
  }
  LinearLayout apps=group("Apps");
  targets=new LinearLayout(this);targets.setGravity(Gravity.CENTER_VERTICAL);
  targets.setPadding(dp(20),dp(15),dp(20),dp(15));apps.addView(targets,-1,-2);
  LinearLayout words=new LinearLayout(this);words.setOrientation(LinearLayout.VERTICAL);
  words.addView(text("Destination apps",17,ink,false));count=text("",14,blue,false);words.addView(count);
  targets.addView(words,new LinearLayout.LayoutParams(0,-2,1));
  targets.addView(text("›",25,muted,false));
  targets.setBackground(new RippleDrawable(ColorStateList.valueOf(0x30888888),null,new ColorDrawable(Color.WHITE)));
  targets.setOnClickListener(v->startActivity(new Intent(this,Picker.class)));
  hint=text("Samsung will ask you to unlock Secure Folder when needed.",14,muted,false);
  hint.setPadding(dp(18),dp(12),dp(18),0);body.addView(hint);
  setContentView(root);
  int flags=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
  getWindow().getInsetsController().setSystemBarsAppearance(dark?0:flags,flags);
 }
 @Override protected void onResume(){super.onResume();refresh();Destinations.sync(this);}
}
