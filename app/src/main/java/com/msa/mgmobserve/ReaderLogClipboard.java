package com.msa.mgmobserve;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.os.PersistableBundle;
import android.widget.Toast;

/** User-triggered local clipboard write; screenshot settings stay unchanged. */
final class ReaderLogClipboard {
    private ReaderLogClipboard(){}
    static void copy(Context context,ReaderDiagnostics diagnostics){
        String text=ReaderLogExport.format(diagnostics.read());
        if(text.isEmpty()){note(context,"Tiada rekod bacaan setempat untuk disalin");return;}
        try{
            ClipboardManager clipboard=context.getSystemService(ClipboardManager.class);
            if(clipboard==null){note(context,"Papan klip Android tidak tersedia");return;}
            ClipData clip=ClipData.newPlainText("Log bacaan MGO",text);
            PersistableBundle extras=new PersistableBundle();
            extras.putBoolean("android.content.extra.IS_SENSITIVE",true);
            clip.getDescription().setExtras(extras);
            clipboard.setPrimaryClip(clip);
            note(context,"Log disalin. Buka chat dan tampal.");
        }catch(RuntimeException failure){note(context,"Log belum disalin. Cuba Salin log bacaan dari halaman utama MGO.");}
    }
    private static void note(Context c,String text){Toast.makeText(c,text,Toast.LENGTH_LONG).show();}
}
