package ru.arkd7.adblock;
import android.app.*;import android.os.*;import android.content.*;import android.net.VpnService;import android.graphics.Color;import android.graphics.Typeface;import android.graphics.drawable.GradientDrawable;import android.view.*;import android.widget.*;
public class MainActivity extends Activity {
 final Handler h=new Handler(Looper.getMainLooper()); TextView status,count,allowed,uptime; Button toggle; static final int BG=0xff101817,FG=0xffe6f4ee,GREEN=0xff58e6ae;
 int dp(int n){return (int)(n*getResources().getDisplayMetrics().density+.5f);}
 TextView label(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);return t;}
 GradientDrawable shape(int color,int r){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(r));return d;}
 void add(LinearLayout l,View v,int gap){LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2);p.topMargin=dp(gap);l.addView(v,p);}
 @Override public void onCreate(Bundle b){super.onCreate(b);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);ScrollView sc=new ScrollView(this);sc.setFillViewport(true);sc.setBackgroundColor(BG);LinearLayout l=new LinearLayout(this);l.setOrientation(1);l.setPadding(dp(24),dp(28),dp(24),dp(24));sc.addView(l);setContentView(sc);
 TextView title=label("AdBlock",36,FG);title.setTypeface(null,Typeface.BOLD);add(l,title,0);add(l,label("by @arkd7  •  Локальная защита",15,GREEN),4);
 ImageView icon=new ImageView(this);icon.setImageResource(ru.arkd7.adblock.R.drawable.shield);LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(110),dp(110));ip.gravity=Gravity.CENTER;ip.topMargin=dp(35);l.addView(icon,ip);
 status=label("",24,FG);status.setGravity(Gravity.CENTER);add(l,status,18);toggle=new Button(this);toggle.setAllCaps(false);toggle.setTextSize(18);toggle.setTextColor(BG);toggle.setBackground(shape(GREEN,22));toggle.setMinHeight(dp(58));add(l,toggle,20);toggle.setOnClickListener(v->{if(FilterService.running){stopService(new Intent(this,FilterService.class));}else{Intent i=VpnService.prepare(this);if(i!=null)startActivityForResult(i,41);else startProtection();} });
 LinearLayout panel=new LinearLayout(this);panel.setOrientation(1);panel.setPadding(dp(20),dp(20),dp(20),dp(20));panel.setBackground(shape(0xff20322e,20));add(l,panel,28);add(panel,label("Статистика текущего сеанса",16,FG),0);count=label("",30,GREEN);add(panel,count,10);allowed=label("",16,FG);add(panel,allowed,10);uptime=label("",16,FG);add(panel,uptime,10);
 add(l,label("DNS-фильтрация без ROOT. Запросы к разрешённым доменам передаются через HTTPS в Cloudflare DNS. Содержимое HTTPS не перехватывается.",14,0xffa4bbb1),24);add(l,label("Не блокирует рекламу, встроенную в основной контент, и запросы, обходящие системный DNS. Другой VPN одновременно работать не сможет.",14,0xffa4bbb1),12);refresh.run();}
 void startProtection(){startForegroundService(new Intent(this,FilterService.class));}
 @Override protected void onActivityResult(int r,int c,Intent d){super.onActivityResult(r,c,d);if(r==41&&c==RESULT_OK)startProtection();}
 final Runnable refresh=new Runnable(){public void run(){boolean on=FilterService.running;status.setText(on?"Защита активна":"Защита выключена");status.setTextColor(on?GREEN:FG);toggle.setText(on?"Выключить защиту":"Включить защиту");count.setText(FilterService.blocked.get()+" заблокировано");allowed.setText("Разрешено: "+FilterService.allowed.get());long s=on?(SystemClock.elapsedRealtime()-FilterService.started)/1000:0;uptime.setText(String.format(java.util.Locale.ROOT,"Время защиты: %02d:%02d:%02d",s/3600,s/60%60,s%60));h.postDelayed(this,500);}};
 @Override public void onDestroy(){h.removeCallbacks(refresh);super.onDestroy();}
}
