package com.example.proyecto;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/**
 * Se ejecuta cuando suena la alarma diaria (manda el aviso y programa la del día siguiente)
 * y cuando el teléfono se reinicia o la app se actualiza (vuelve a programar la alarma).
 */
public class RecordatorioReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        String accion = intent == null ? null : intent.getAction();

        if (Recordatorios.ACCION_ALARMA.equals(accion)) {
            Recordatorios.revisarYNotificar(context, false);
        }
        // Tanto tras la alarma como tras reinicio/actualización: dejar lista la siguiente.
        Recordatorios.reprogramar(context);
    }
}
