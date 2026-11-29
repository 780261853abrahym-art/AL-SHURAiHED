package com.alshuraihed.app;

import android.app.*;
import android.os.Bundle;
import android.graphics.Color;
import android.net.Uri;
import android.content.*;
import android.view.*;
import android.widget.*;
import org.json.*;

import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private static final String PREF="shuraihed_data";
    private static final String KEY="db";
    private JSONObject db;
    private LinearLayout root, content;
    private TextView summary;
    private final int BG=Color.rgb(13,19,31), PANEL=Color.rgb(25,35,52), GOLD=Color.rgb(220,174,82);
    private static final int PICK_BACKUP=7101, RESTORE_BACKUP=7102, PICK_BG=7103;

    @Override public void onCreate(Bundle b) {
        super.onCreate(b);
        loadDb();
        buildShell();
        showDashboard();
    }

    private void loadDb() {
        try { db=new JSONObject(getSharedPreferences(PREF,0).getString(KEY,"{}")); }
        catch(Exception e) { db=new JSONObject(); }
        ensureArray("workers"); ensureArray("projects"); ensureArray("transactions"); ensureArray("attendance");
    }
    private void ensureArray(String k) { if(!db.has(k)) try{db.put(k,new JSONArray());}catch(Exception ignored){} }
    private JSONArray arr(String k) { JSONArray a=db.optJSONArray(k); return a==null?new JSONArray():a; }
    private void saveDb() {
        getSharedPreferences(PREF,0).edit().putString(KEY,db.toString()).apply();
    }
    private String today() { return new SimpleDateFormat("yyyy-MM-dd",Locale.US).format(new Date()); }
    private int dp(int x) { return (int)(x*getResources().getDisplayMetrics().density+.5f); }

    private void buildShell() {
        root=new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(BG);
        root.setPadding(dp(14),dp(12),dp(14),dp(10)); root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        TextView title=new TextView(this); title.setText("『 AL-SHURAiHED 』\nإدارة العمال والمشاريع");
        title.setTextColor(Color.WHITE); title.setTextSize(23); title.setGravity(Gravity.CENTER); title.setPadding(0,dp(8),0,dp(14));
        title.setTypeface(null,1); root.addView(title,new LinearLayout.LayoutParams(-1,-2));
        summary=new TextView(this); summary.setTextColor(GOLD); summary.setTextSize(15); summary.setGravity(Gravity.CENTER);
        summary.setPadding(dp(8),dp(10),dp(8),dp(10)); summary.setBackgroundColor(PANEL);
        root.addView(summary,new LinearLayout.LayoutParams(-1,-2));
        ScrollView scroll=new ScrollView(this); content=new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(0,dp(10),0,dp(18)); scroll.addView(content); root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout nav=new LinearLayout(this); nav.setOrientation(LinearLayout.HORIZONTAL);
        String[][] buttons={{"الرئيسية","home"},{"العمال","workers"},{"الحضور","attendance"},{"المشاريع","projects"},{"الحسابات","accounts"},{"التقارير","reports"},{"الإعدادات","settings"}};
        for(String[] b:buttons){ Button x=smallButton(b[0]); x.setTextSize(11); x.setOnClickListener(v->navigate(b[1])); nav.addView(x,new LinearLayout.LayoutParams(0,dp(48),1)); }
        root.addView(nav,new LinearLayout.LayoutParams(-1,-2));
        setContentView(root); updateSummary();
    }
    private Button smallButton(String s){ Button b=new Button(this); b.setText(s); b.setTextColor(Color.WHITE); b.setAllCaps(false); b.setTextSize(13); b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(PANEL)); return b; }
    private Button action(String s,Runnable r){ Button b=smallButton(s); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,dp(5),0,dp(5)); content.addView(b,p); b.setOnClickListener(v->r.run()); return b; }
    private void heading(String s){ TextView t=new TextView(this); t.setText(s); t.setTextColor(GOLD); t.setTextSize(19); t.setTypeface(null,1); t.setPadding(0,dp(12),0,dp(5)); content.addView(t); }
    private void line(String s){ TextView t=new TextView(this); t.setText(s); t.setTextColor(Color.WHITE); t.setTextSize(15); t.setPadding(dp(10),dp(9),dp(10),dp(9)); t.setBackgroundColor(PANEL); LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,-2); p.setMargins(0,dp(3),0,dp(3)); content.addView(t,p); }
    private void navigate(String page){ switch(page){case "home":showDashboard();break;case "workers":showWorkers();break;case "attendance":showAttendance();break;case "projects":showProjects();break;case "accounts":showAccounts();break;case "reports":showReports();break;case "settings":showSettings();break;} }
    private void updateSummary(){
        int wc=arr("workers").length(), pc=arr("projects").length(); long bal=0;
        JSONArray tx=arr("transactions"); for(int i=0;i<tx.length();i++){JSONObject o=tx.optJSONObject(i); if(o!=null) bal+=o.optLong("amount")*(o.optString("kind").equals("دخل")?1:-1);}
        summary.setText("العمال: "+wc+"   |   المشاريع: "+pc+"   |   صافي الحسابات: "+bal+" ريال");
    }
    private void clear(String title){content.removeAllViews(); heading(title); updateSummary();}
    private void showDashboard(){
        clear("الرئيسية");
        line("مرحباً بك في نظام الشريهد لإدارة العمال والمشاريع");
        line("أجر العامل العادي: 17,000 ريال يومياً");
        line("أجر المعلم: 25,000 ريال يومياً");
        action("إضافة عامل جديد",()->workerDialog(null,-1));
        action("تسجيل حضور اليوم",()->showAttendance());
        action("إضافة مشروع",()->projectDialog());
        action("تسجيل دخل أو مصروف",()->transactionDialog());
        action("فتح التقارير",()->showReports());
    }

    private void showWorkers(){
        clear("إدارة العمال");
        action("＋ إضافة عامل",()->workerDialog(null,-1));
        JSONArray a=arr("workers");
        if(a.length()==0) line("لا يوجد عمال مسجلون حتى الآن");
        for(int i=0;i<a.length();i++){
            final int idx=i; JSONObject w=a.optJSONObject(i); if(w==null)continue;
            String nm=w.optString("name"), type=w.optString("type"), wage=String.valueOf(w.optInt("wage"));
            line((i+1)+". "+nm+" — "+type+" — "+wage+" ريال/يوم");
            action("تعديل / حذف: "+nm,()->new AlertDialog.Builder(this).setTitle(nm).setItems(new String[]{"تعديل البيانات","حذف العامل"},(d,n)->{if(n==0)workerDialog(w,idx);else new AlertDialog.Builder(this).setMessage("تأكيد حذف العامل؟").setPositiveButton("حذف",(dd,ww)->{JSONArray nw=removeAt(arr("workers"),idx);put("workers",nw);showWorkers();}).setNegativeButton("إلغاء",null).show();}).show());
        }
    }
    private JSONArray removeAt(JSONArray old,int index){JSONArray n=new JSONArray();for(int i=0;i<old.length();i++)if(i!=index)n.put(old.opt(i));return n;}
    private void workerDialog(JSONObject old,int index){
        LinearLayout f=form(); EditText name=edit("اسم العامل"); f.addView(name);
        Spinner type=new Spinner(this); String[] types={"عامل عادي","معلم"}; type.setAdapter(new ArrayAdapter<String>(this,android.R.layout.simple_spinner_dropdown_item,types)); f.addView(type);
        EditText wage=edit("الأجر اليومي (افتراضي حسب النوع)"); wage.setInputType(2); f.addView(wage);
        if(old!=null){name.setText(old.optString("name"));type.setSelection(old.optString("type").equals("معلم")?1:0);wage.setText(String.valueOf(old.optInt("wage")));}
        type.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){} public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){if(wage.getText().length()==0)wage.setText(pos==0?"17000":"25000");}});
        new AlertDialog.Builder(this).setTitle(old==null?"إضافة عامل":"تعديل عامل").setView(f).setPositiveButton("حفظ",(d,w)->{
            String n=name.getText().toString().trim(); if(n.isEmpty()){toast("اكتب اسم العامل");return;}
            int pos=type.getSelectedItemPosition(); int pay=parse(wage.getText().toString(),pos==0?17000:25000);
            JSONObject obj=new JSONObject();try{obj.put("name",n);obj.put("type",types[pos]);obj.put("wage",pay); if(old!=null)obj.put("id",old.optString("id"));else obj.put("id",UUID.randomUUID().toString());}catch(Exception e){}
            JSONArray a=arr("workers"); if(index>=0){a=replaceAt(a,index,obj);}else a.put(obj);put("workers",a);showWorkers();
        }).setNegativeButton("إلغاء",null).show();
    }
    private JSONArray replaceAt(JSONArray a,int idx,JSONObject o){JSONArray n=new JSONArray();for(int i=0;i<a.length();i++)n.put(i==idx?o:a.opt(i));return n;}

    private void showAttendance(){
        clear("الحضور والغياب");
        EditText date=edit("التاريخ YYYY-MM-DD");date.setText(today());content.addView(date);
        action("تسجيل حضور عامل",()->attendanceDialog(date.getText().toString(),true));
        action("تسجيل غياب عامل",()->attendanceDialog(date.getText().toString(),false));
        action("عرض سجل اليوم",()->{String day=date.getText().toString().trim();heading("سجل "+day);JSONArray a=arr("attendance");boolean any=false;for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&o.optString("date").equals(day)){line(o.optString("name")+" — "+o.optString("status"));any=true;}}if(!any)line("لا توجد سجلات لهذا التاريخ");});
        heading("ملخص الحضور");
        JSONArray a=arr("attendance"); int present=0,absent=0; for(int i=0;i<a.length();i++){JSONObject o=a.optJSONObject(i);if(o!=null&&o.optString("date").equals(today())){if(o.optString("status").equals("حاضر"))present++;else absent++;}}
        line("حضور اليوم: "+present+" | غياب اليوم: "+absent);
    }
    private void attendanceDialog(String date,boolean present){
        JSONArray workers=arr("workers"); if(workers.length()==0){toast("أضف العمال أولاً");return;}
        String[] names=new String[workers.length()];for(int i=0;i<workers.length();i++)names[i]=workers.optJSONObject(i).optString("name");
        new AlertDialog.Builder(this).setTitle(present?"تسجيل حضور":"تسجيل غياب").setItems(names,(d,which)->{
            JSONObject w=workers.optJSONObject(which), rec=new JSONObject();try{rec.put("workerId",w.optString("id"));rec.put("name",w.optString("name"));rec.put("date",date);rec.put("status",present?"حاضر":"غائب");}catch(Exception e){}
            JSONArray a=arr("attendance"); boolean found=false; for(int i=0;i<a.length();i++){JSONObject x=a.optJSONObject(i);if(x!=null&&x.optString("workerId").equals(w.optString("id"))&&x.optString("date").equals(date)){try{x.put("status",present?"حاضر":"غائب");}catch(Exception e){}found=true;}}
            if(!found)a.put(rec);put("attendance",a);toast("تم حفظ سجل الحضور");showAttendance();
        }).show();
    }

    private void showProjects(){
        clear("المشاريع");
        action("＋ إضافة مشروع",()->projectDialog());
        JSONArray a=arr("projects");if(a.length()==0)line("لا توجد مشاريع مسجلة");
        for(int i=0;i<a.length();i++){JSONObject p=a.optJSONObject(i);if(p!=null)line(p.optString("name")+" — "+p.optString("location")+" — "+p.optString("status"));}
    }
    private void projectDialog(){
        LinearLayout f=form();EditText n=edit("اسم المشروع");f.addView(n);EditText loc=edit("الموقع");f.addView(loc);EditText note=edit("ملاحظات");f.addView(note);
        new AlertDialog.Builder(this).setTitle("مشروع جديد").setView(f).setPositiveButton("حفظ",(d,w)->{if(n.getText().toString().trim().isEmpty()){toast("اكتب اسم المشروع");return;}JSONObject p=new JSONObject();try{p.put("name",n.getText().toString().trim());p.put("location",loc.getText().toString().trim());p.put("note",note.getText().toString().trim());p.put("status","قائم");p.put("created",today());}catch(Exception e){}JSONArray a=arr("projects");a.put(p);put("projects",a);showProjects();}).setNegativeButton("إلغاء",null).show();
    }
    private void showAccounts(){
        clear("الحسابات المالية");
        action("＋ تسجيل دخل",()->transactionDialog("دخل"));
        action("－ تسجيل مصروف",()->transactionDialog("مصروف"));
        action("تسجيل سلفة عامل",()->advanceDialog());
        JSONArray a=arr("transactions");long income=0,expense=0;
        for(int i=0;i<a.length();i++){JSONObject x=a.optJSONObject(i);if(x!=null){if(x.optString("kind").equals("دخل"))income+=x.optLong("amount");else expense+=x.optLong("amount");}}
        line("إجمالي الدخل: "+income+" ريال");line("إجمالي المصروفات: "+expense+" ريال");line("الصافي: "+(income-expense)+" ريال");
        heading("آخر الحركات");for(int i=a.length()-1;i>=0&&i>=a.length()-10;i--){JSONObject x=a.optJSONObject(i);if(x!=null)line(x.optString("date")+" | "+x.optString("kind")+" | "+x.optString("description")+" | "+x.optLong("amount")+" ريال");}
    }
    private void transactionDialog(){transactionDialog("دخل");}
    private void transactionDialog(String kind){
        LinearLayout f=form();EditText desc=edit("البيان");f.addView(desc);EditText amount=edit("المبلغ بالريال");amount.setInputType(2);f.addView(amount);
        new AlertDialog.Builder(this).setTitle("تسجيل "+kind).setView(f).setPositiveButton("حفظ",(d,w)->{long v=parse(amount.getText().toString(),0);if(v<=0){toast("أدخل مبلغاً صحيحاً");return;}JSONObject x=new JSONObject();try{x.put("kind",kind);x.put("description",desc.getText().toString());x.put("amount",v);x.put("date",today());}catch(Exception e){}JSONArray a=arr("transactions");a.put(x);put("transactions",a);showAccounts();}).setNegativeButton("إلغاء",null).show();
    }
    private void advanceDialog(){
        JSONArray workers=arr("workers");if(workers.length()==0){toast("أضف العمال أولاً");return;}String[] names=new String[workers.length()];for(int i=0;i<workers.length();i++)names[i]=workers.optJSONObject(i).optString("name");
        new AlertDialog.Builder(this).setTitle("اختر العامل").setItems(names,(d,which)->{JSONObject w=workers.optJSONObject(which);LinearLayout f=form();EditText amount=edit("مبلغ السلفة");amount.setInputType(2);f.addView(amount);EditText note=edit("ملاحظة");f.addView(note);new AlertDialog.Builder(this).setTitle("سلفة "+w.optString("name")).setView(f).setPositiveButton("حفظ",(dd,ww)->{long v=parse(amount.getText().toString(),0);if(v<=0)return;JSONObject x=new JSONObject();try{x.put("kind","مصروف");x.put("description","سلفة "+w.optString("name")+" - "+note.getText());x.put("amount",v);x.put("date",today());x.put("workerId",w.optString("id"));}catch(Exception e){}JSONArray a=arr("transactions");a.put(x);put("transactions",a);showAccounts();}).setNegativeButton("إلغاء",null).show();}).show();
    }

    private void showReports(){
        clear("التقارير");
        long income=0,expense=0;JSONArray tx=arr("transactions");for(int i=0;i<tx.length();i++){JSONObject x=tx.optJSONObject(i);if(x!=null){if(x.optString("kind").equals("دخل"))income+=x.optLong("amount");else expense+=x.optLong("amount");}}
        line("تقرير حتى تاريخ "+today());line("عدد العمال: "+arr("workers").length());line("عدد المشاريع: "+arr("projects").length());
        line("إجمالي الدخل: "+income+" ريال");line("إجمالي المصروفات: "+expense+" ريال");line("صافي الحسابات: "+(income-expense)+" ريال");
        int present=0,absent=0;JSONArray at=arr("attendance");for(int i=0;i<at.length();i++){JSONObject x=at.optJSONObject(i);if(x!=null&&x.optString("date").equals(today())){if(x.optString("status").equals("حاضر"))present++;else absent++;}}
        line("حضور اليوم: "+present+" | غياب اليوم: "+absent);
        action("نسخ احتياطي للبيانات",()->backup());
    }
    private void showSettings(){
        clear("الإعدادات والنسخ الاحتياطي");
        line("البيانات محفوظة محلياً على هذا الهاتف");
        action("تصدير نسخة احتياطية",()->backup());
        action("استعادة نسخة احتياطية",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("application/json");i.addCategory(Intent.CATEGORY_OPENABLE);startActivityForResult(i,RESTORE_BACKUP);});
        action("اختيار صورة خلفية",()->{Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);i.setType("image/*");i.addCategory(Intent.CATEGORY_OPENABLE);i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);startActivityForResult(i,PICK_BG);});
        action("معلومات الأجور",()->new AlertDialog.Builder(this).setMessage("العامل العادي: 17,000 ريال يومياً\nالمعلم: 25,000 ريال يومياً\nيمكن تعديل الأجر عند إضافة العامل.").setPositiveButton("حسناً",null).show());
        line("ملاحظة: النسخة الحالية تحفظ البيانات على الجهاز فقط، ولا تتزامن تلقائياً عبر الإنترنت.");
    }
    private void backup(){Intent i=new Intent(Intent.ACTION_CREATE_DOCUMENT);i.addCategory(Intent.CATEGORY_OPENABLE);i.setType("application/json");i.putExtra(Intent.EXTRA_TITLE,"AL-SHURAiHED-backup-"+today()+".json");startActivityForResult(i,PICK_BACKUP);}
    @Override protected void onActivityResult(int req,int res,Intent data){super.onActivityResult(req,res,data);if(res!=RESULT_OK||data==null)return;try{
        if(req==PICK_BACKUP){java.io.OutputStream os=getContentResolver().openOutputStream(data.getData());os.write(db.toString(2).getBytes("UTF-8"));os.close();toast("تم تصدير النسخة الاحتياطية");}
        else if(req==RESTORE_BACKUP){java.io.InputStream is=getContentResolver().openInputStream(data.getData());java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();byte[] buf=new byte[4096];int n;while((n=is.read(buf))>0)out.write(buf,0,n);is.close();db=new JSONObject(new String(out.toByteArray(),"UTF-8"));ensureArray("workers");ensureArray("projects");ensureArray("transactions");ensureArray("attendance");saveDb();showDashboard();toast("تمت استعادة البيانات");}
        else if(req==PICK_BG){getContentResolver().takePersistableUriPermission(data.getData(),Intent.FLAG_GRANT_READ_URI_PERMISSION);getSharedPreferences(PREF,0).edit().putString("background",data.getData().toString()).apply();toast("تم حفظ اختيار الصورة. تخصيص عرض الخلفية سيُفعّل في تحديث الواجهة.");}
    }catch(Exception e){toast("تعذر تنفيذ العملية: "+e.getMessage());}}
    private LinearLayout form(){LinearLayout f=new LinearLayout(this);f.setOrientation(LinearLayout.VERTICAL);f.setPadding(dp(12),dp(5),dp(12),dp(5));return f;}
    private EditText edit(String hint){EditText e=new EditText(this);e.setHint(hint);e.setTextColor(Color.BLACK);e.setHintTextColor(Color.GRAY);e.setSingleLine(true);return e;}
    private int parse(String s,int fallback){try{return Integer.parseInt(s.trim());}catch(Exception e){return fallback;}}
    private void put(String k,JSONArray a){try{db.put(k,a);}catch(Exception ignored){}saveDb();updateSummary();}
    private void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
}
