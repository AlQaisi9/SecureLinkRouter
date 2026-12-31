package io.github.alqaisi9.securelinkrouter.ui.preferences;
import android.app.*;
import android.graphics.drawable.*;
import android.graphics.Typeface;
import android.content.res.*;
import android.content.*;
import android.content.pm.*;
import android.os.*;
import android.view.*;
import android.widget.*;
import android.text.*;
import java.util.*;
import io.github.alqaisi9.securelinkrouter.*;

public final class Picker extends Activity {
 private final List<ApplicationInfo> apps=new ArrayList<>(),shown=new ArrayList<>();
 private final Map<String,String> names=new HashMap<>();
 private final android.util.LruCache<String,android.graphics.drawable.Drawable.ConstantState> icons=new android.util.LruCache<>(48);
 private Set<String> selected;
 private Switch limit;
 private EditText search;
 private ListView list;
 private Button save;
 private int panel,ink,blue,muted,divider;
 private GradientDrawable rounded(int color,int radius){
  GradientDrawable g=new GradientDrawable();g.setColor(color);g.setCornerRadius(dp(radius));return g;
 }
 private TextView empty,hint;
 private int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 private void update(){
  boolean restricted=limit.isChecked();
  limit.setText("Only selected apps ("+selected.size()+")");
  hint.setText(restricted?
   "Only links to selected apps use your routing setting. Links to other apps open as usual in your main profile.":
   "Your routing setting applies to all eligible apps. Turn this on to choose individual apps.");
  empty.setText(restricted?"No matching apps":"All eligible apps are included");
  empty.setVisibility(!restricted||shown.isEmpty()?View.VISIBLE:View.GONE);
  list.setVisibility(restricted&&!shown.isEmpty()?View.VISIBLE:View.GONE);
  search.setVisibility(restricted?View.VISIBLE:View.GONE);
  search.setEnabled(restricted);
  save.setEnabled(!restricted || !selected.isEmpty());
  save.setAlpha(save.isEnabled()?1f:0.4f);
 }
 private void filter(){
  String q=search.getText().toString().trim().toLowerCase(Locale.ROOT);
  shown.clear();
  for(ApplicationInfo a:apps)if((names.get(a.packageName)+" "+a.packageName).toLowerCase(Locale.ROOT).contains(q))shown.add(a);
  // apps is alphabetical. Stable sorting preserves that order within each group.
  shown.sort(Comparator.comparing(a->!selected.contains(a.packageName)));
  ((BaseAdapter)list.getAdapter()).notifyDataSetChanged();
  list.setSelection(0);update();
 }
 @Override protected void onSaveInstanceState(Bundle out){
  super.onSaveInstanceState(out);
  out.putStringArrayList("apps",new ArrayList<>(selected));
  out.putBoolean("limit",limit.isChecked());
  out.putString("search",search.getText().toString());
 }
 @Override protected void onCreate(Bundle state){
  super.onCreate(state);
  PackageManager pm=getPackageManager();
  selected=state==null?Destinations.selected(this):new HashSet<>(state.getStringArrayList("apps"));
  boolean dark=(getResources().getConfiguration().uiMode&Configuration.UI_MODE_NIGHT_MASK)==Configuration.UI_MODE_NIGHT_YES;
  panel=dark?0xff171719:0xffffffff;ink=dark?0xfff7f7fa:0xff111114;
  muted=dark?0xffaeafb6:0xff62636b;blue=dark?0xff90baff:0xff125ac9;
  divider=dark?0xff343438:0xffe9e9ed;
  LinearLayout box=new LinearLayout(this);box.setOrientation(LinearLayout.VERTICAL);
  box.setBackgroundColor(dark?0xff000000:0xfff2f2f6);
  box.setOnApplyWindowInsetsListener((v,i)->{
   android.graphics.Insets s=i.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.ime()|WindowInsets.Type.displayCutout());
   v.setPadding(dp(12)+s.left,dp(4)+s.top,dp(12)+s.right,dp(6)+s.bottom);return i;});
  LinearLayout bar=new LinearLayout(this);bar.setGravity(Gravity.CENTER_VERTICAL);
  TextView back=new TextView(this);back.setText("‹");back.setTextSize(37);back.setTextColor(ink);
  back.setContentDescription("Back");back.setGravity(Gravity.CENTER);back.setOnClickListener(v->finish());
  bar.addView(back,dp(46),dp(54));
  TextView title=new TextView(this);title.setText("Destination apps");title.setTextSize(22);
  title.setTypeface(Typeface.create("sans-serif-medium",0));title.setTextColor(ink);bar.addView(title);box.addView(bar);
  limit=new Switch(this);limit.setMinHeight(dp(58));limit.setTextSize(16);limit.setTextColor(ink);
  limit.setPadding(dp(18),dp(8),dp(18),dp(8));limit.setBackground(rounded(panel,24));
  limit.setTypeface(Typeface.create("sans-serif-medium",0));
  int[][] states={{android.R.attr.state_checked},{}};
  limit.setTrackTintList(new ColorStateList(states,new int[]{0xff316fe2,0xff8c8e96}));
  limit.setThumbTintList(ColorStateList.valueOf(0xffffffff));
  box.addView(limit,-1,-2);
  hint=new TextView(this);hint.setTextSize(14);hint.setTextColor(muted);
  hint.setPadding(dp(16),dp(10),dp(16),0);box.addView(hint,-1,-2);
  limit.setChecked(state==null?Destinations.filtered(pm):state.getBoolean("limit"));
  search=new EditText(this);search.setHint("Search apps or packages");search.setSingleLine();
  search.setTextColor(ink);search.setHintTextColor(muted);search.setTextSize(16);
  search.setPadding(dp(16),0,dp(16),0);search.setBackground(rounded(panel,24));
  android.graphics.drawable.Drawable glass=getDrawable(android.R.drawable.ic_menu_search).mutate();
  glass.setTint(muted);glass.setBounds(0,0,dp(22),dp(22));
  search.setCompoundDrawablesRelative(glass,null,null,null);search.setCompoundDrawablePadding(dp(9));
  LinearLayout.LayoutParams searchParams=new LinearLayout.LayoutParams(-1,dp(48));
  searchParams.setMargins(0,dp(10),0,dp(10));box.addView(search,searchParams);
  if(state!=null)search.setText(state.getString("search"));
  list=new ListView(this);list.setBackground(rounded(panel,24));list.setClipToOutline(true);
  list.setDivider(new InsetDrawable(new ColorDrawable(divider),dp(68),0,dp(14),0));list.setDividerHeight(1);
  list.setPadding(0,dp(5),0,dp(5));box.addView(list,new LinearLayout.LayoutParams(-1,0,1));
  empty=new TextView(this);empty.setTextColor(muted);empty.setGravity(Gravity.CENTER);empty.setTextSize(16);
  box.addView(empty,new LinearLayout.LayoutParams(-1,0,1));
  save=new Button(this);save.setText("Save");save.setAllCaps(false);save.setTextColor(0xffffffff);
  save.setTextSize(17);save.setBackgroundTintList(null);
  save.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33ffffff),rounded(0xff155acb,26),null));
  LinearLayout.LayoutParams footer=new LinearLayout.LayoutParams(-1,dp(48));footer.setMargins(dp(36),dp(10),dp(36),dp(4));box.addView(save,footer);
  save.setOnClickListener(v->{if(Mode.read(pm)!=Mode.OFF)Destinations.save(this,limit.isChecked(),selected);finish();});
  limit.setOnCheckedChangeListener((b,on)->update());
  list.setAdapter(new BaseAdapter(){
   public int getCount(){return shown.size();}
   public ApplicationInfo getItem(int i){return shown.get(i);}
   public long getItemId(int i){return i;}
   public View getView(int i,View old,ViewGroup parent){
    LinearLayout row=(LinearLayout)old;
    if(row==null){
     row=new LinearLayout(Picker.this);
     row.setGravity(Gravity.CENTER_VERTICAL);row.setMinimumHeight(dp(72));
     row.setPadding(dp(14),dp(6),dp(9),dp(6));
     ImageView icon=new ImageView(Picker.this);
     icon.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO);
     row.addView(icon,dp(42),dp(42));
     LinearLayout labels=new LinearLayout(Picker.this);
     labels.setOrientation(LinearLayout.VERTICAL);labels.setPadding(dp(12),0,dp(6),0);
     TextView title=new TextView(Picker.this);title.setTextSize(16);title.setTextColor(ink);
     TextView subtitle=new TextView(Picker.this);subtitle.setTextSize(12);subtitle.setTextColor(muted);
     labels.addView(title);labels.addView(subtitle);
     row.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
     CheckBox check=new CheckBox(Picker.this);
     check.setButtonTintList(new ColorStateList(states,new int[]{blue,muted}));
     check.setClickable(false);check.setFocusable(false);
     row.addView(check);
    }
    ApplicationInfo a=getItem(i);String pkg=a.packageName;
    ImageView icon=(ImageView)row.getChildAt(0);
    android.graphics.drawable.Drawable.ConstantState cached=icons.get(pkg);
    android.graphics.drawable.Drawable drawable=cached==null?a.loadIcon(pm):cached.newDrawable(getResources());
    if(cached==null && drawable!=null && drawable.getConstantState()!=null)icons.put(pkg,drawable.getConstantState());
    icon.setImageDrawable(drawable);
    LinearLayout labels=(LinearLayout)row.getChildAt(1);
    ((TextView)labels.getChildAt(0)).setText(names.get(pkg));
    ((TextView)labels.getChildAt(1)).setText(pkg);
    CheckBox check=(CheckBox)row.getChildAt(2);
    ((TextView)labels.getChildAt(0)).setTextColor(selected.contains(pkg)?blue:ink);
    check.setChecked(selected.contains(pkg));check.setContentDescription(names.get(pkg));
    row.setOnClickListener(v->{
     if(!selected.remove(pkg))selected.add(pkg);
     update();filter();
    });
    return row;
   }
  });
  search.addTextChangedListener(new TextWatcher(){
   public void beforeTextChanged(CharSequence s,int a,int b,int c){}
   public void onTextChanged(CharSequence s,int a,int b,int c){filter();}
   public void afterTextChanged(Editable e){}
  });
  setContentView(box);update();
  int flags=WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS|WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS;
  getWindow().getInsetsController().setSystemBarsAppearance(dark?0:flags,flags);
  new Thread(()->{
   List<ApplicationInfo> found=new ArrayList<>();
   Set<String> visible=Destinations.selected(this);
   for(ResolveInfo info:pm.queryIntentActivities(new Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER),0))visible.add(info.activityInfo.packageName);
   Map<String,String> labels=new HashMap<>();
   for(ApplicationInfo a:pm.getInstalledApplications(0)){
    if(a.packageName.equals(Mode.PKG)||!a.enabled)continue;
    if((a.flags&ApplicationInfo.FLAG_SYSTEM)!=0 && !visible.contains(a.packageName))continue;
    labels.put(a.packageName,a.loadLabel(pm).toString());found.add(a);
   }
   found.sort(Comparator.comparing(a->labels.get(a.packageName),String.CASE_INSENSITIVE_ORDER));
   runOnUiThread(()->{if(!isDestroyed()){names.putAll(labels);apps.addAll(found);filter();}});
  }).start();
 }
}
