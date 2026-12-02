package com.example.proyecto;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.AlarmManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;

import java.util.Calendar;
import java.util.List;

/**
 * Ajustes de recordatorios + programación diaria + notificación de próximas dosis.
 * Todo vive aquí para que Configuracion, MainActivity y el receptor usen lo mismo.
 */
public final class Recordatorios {

    private Recordatorios() {}

    // ----- SharedPreferences -----
    public static final String PREFS_AJUSTES = "ajustes";
    public static final String KEY_NOTIFICACIONES = "notificaciones";
    public static final String KEY_RECORDATORIOS = "recordatorios";
    public static final String KEY_DIAS_ANTES = "dias_antes";
    public static final String KEY_HORA = "hora_aviso";
    public static final String KEY_MINUTO = "minuto_aviso";
    /** Usuario al que se le mandan los avisos (el último que inició sesión). */
    public static final String KEY_USUARIO_AVISOS = "usuario_avisos";

    public static final int DIAS_ANTES_POR_DEFECTO = 3;
    public static final int HORA_POR_DEFECTO = 9;
    public static final int MINUTO_POR_DEFECTO = 0;

    /** Opciones que se muestran en el ajuste "Anticipación". */
    public static final int[] OPCIONES_DIAS = {0, 1, 3, 7};

    // ----- Notificaciones / alarmas -----
    public static final String CANAL_ID = "recordatorios_vacunas";
    private static final int NOTIF_ID = 1001;
    private static final int ALARMA_REQUEST_CODE = 2001;
    public static final String ACCION_ALARMA = "com.example.proyecto.ACCION_RECORDATORIO";

    /** Las dosis vencidas se siguen avisando hasta este número de días (para no avisar por siempre). */
    public static final int DIAS_MAXIMO_VENCIDA = 30;

    private static SharedPreferences prefs(Context c) {
        return c.getApplicationContext().getSharedPreferences(PREFS_AJUSTES, Context.MODE_PRIVATE);
    }

    // =============== Lectura / escritura de ajustes ===============

    public static boolean notificacionesActivas(Context c) {
        return prefs(c).getBoolean(KEY_NOTIFICACIONES, true);
    }

    public static boolean recordatoriosActivos(Context c) {
        return prefs(c).getBoolean(KEY_RECORDATORIOS, true);
    }

    /** Los avisos de dosis solo salen si ambos interruptores están activos. */
    public static boolean avisosDeDosisHabilitados(Context c) {
        return notificacionesActivas(c) && recordatoriosActivos(c);
    }

    public static int diasAntes(Context c) {
        return prefs(c).getInt(KEY_DIAS_ANTES, DIAS_ANTES_POR_DEFECTO);
    }

    public static int hora(Context c) {
        return prefs(c).getInt(KEY_HORA, HORA_POR_DEFECTO);
    }

    public static int minuto(Context c) {
        return prefs(c).getInt(KEY_MINUTO, MINUTO_POR_DEFECTO);
    }

    public static void guardarNotificaciones(Context c, boolean activo) {
        prefs(c).edit().putBoolean(KEY_NOTIFICACIONES, activo).apply();
        reprogramar(c);
    }

    public static void guardarRecordatorios(Context c, boolean activo) {
        prefs(c).edit().putBoolean(KEY_RECORDATORIOS, activo).apply();
        reprogramar(c);
    }

    public static void guardarDiasAntes(Context c, int dias) {
        prefs(c).edit().putInt(KEY_DIAS_ANTES, dias).apply();
    }

    public static void guardarHora(Context c, int hora, int minuto) {
        prefs(c).edit().putInt(KEY_HORA, hora).putInt(KEY_MINUTO, minuto).apply();
        reprogramar(c);
    }

    public static void guardarUsuarioAvisos(Context c, int idUsuario) {
        prefs(c).edit().putInt(KEY_USUARIO_AVISOS, idUsuario).apply();
        reprogramar(c);
    }

    public static int usuarioAvisos(Context c) {
        return prefs(c).getInt(KEY_USUARIO_AVISOS, -1);
    }

    /** Al cerrar sesión: nadie recibe avisos y se cancela la alarma. */
    public static void limpiarUsuarioAvisos(Context c) {
        prefs(c).edit().remove(KEY_USUARIO_AVISOS).apply();
        cancelarAlarma(c);
    }

    /** Texto para mostrar en Ajustes: "3 días antes", "El mismo día"... */
    public static String textoDiasAntes(int dias) {
        if (dias <= 0) return "El mismo día";
        return dias + (dias == 1 ? " día antes" : " días antes");
    }

    // =============== Permiso (Android 13+) ===============

    public static boolean necesitaPedirPermiso(Context c) {
        return Build.VERSION.SDK_INT >= 33
                && ContextCompat.checkSelfPermission(c, Manifest.permission.POST_NOTIFICATIONS)
                != PackageManager.PERMISSION_GRANTED;
    }

    private static boolean puedeNotificar(Context c) {
        if (necesitaPedirPermiso(c)) return false;
        return NotificationManagerCompat.from(c).areNotificationsEnabled();
    }

    // =============== Canal ===============

    public static void crearCanal(Context c) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel canal = new NotificationChannel(
                    CANAL_ID, "Recordatorios de vacunas", NotificationManager.IMPORTANCE_DEFAULT);
            canal.setDescription("Avisos cuando se acerca la próxima dosis de tus mascotas");
            NotificationManager nm = c.getSystemService(NotificationManager.class);
            if (nm != null) nm.createNotificationChannel(canal);
        }
    }

    // =============== Programación de la alarma diaria ===============

    private static PendingIntent crearPendingIntent(Context c) {
        Intent intent = new Intent(c, RecordatorioReceiver.class);
        intent.setAction(ACCION_ALARMA);
        return PendingIntent.getBroadcast(c, ALARMA_REQUEST_CODE, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    /** Programa la próxima alarma si hay usuario y los avisos están activos; si no, la cancela. */
    public static void reprogramar(Context c) {
        Context app = c.getApplicationContext();
        if (usuarioAvisos(app) <= 0 || !avisosDeDosisHabilitados(app)) {
            cancelarAlarma(app);
            return;
        }

        Calendar proxima = Calendar.getInstance();
        proxima.set(Calendar.HOUR_OF_DAY, hora(app));
        proxima.set(Calendar.MINUTE, minuto(app));
        proxima.set(Calendar.SECOND, 0);
        proxima.set(Calendar.MILLISECOND, 0);
        if (proxima.getTimeInMillis() <= System.currentTimeMillis()) {
            proxima.add(Calendar.DAY_OF_YEAR, 1);
        }

        AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        // Alarma inexacta: no necesita permisos especiales. Cada disparo programa la del día siguiente.
        am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, proxima.getTimeInMillis(), crearPendingIntent(app));
    }

    public static void cancelarAlarma(Context c) {
        Context app = c.getApplicationContext();
        AlarmManager am = (AlarmManager) app.getSystemService(Context.ALARM_SERVICE);
        if (am != null) am.cancel(crearPendingIntent(app));
    }

    // =============== Revisar dosis y notificar ===============

    /**
     * Busca las dosis próximas del usuario y muestra UNA notificación con el resumen.
     * @param ignorarAjustes true para la prueba manual desde Ajustes (ignora los interruptores).
     * @return cuántas dosis se avisaron (0 si no había, o si no se pudo notificar)
     */
    @SuppressLint("MissingPermission")
    public static int revisarYNotificar(Context c, boolean ignorarAjustes) {
        Context app = c.getApplicationContext();
        int idUsuario = usuarioAvisos(app);
        if (idUsuario <= 0) return 0;
        if (!ignorarAjustes && !avisosDeDosisHabilitados(app)) return 0;

        DataBaseHelper db = new DataBaseHelper(app);
        List<DosisProxima> dosis = db.obtenerDosisProximas(idUsuario, diasAntes(app));
        if (dosis.isEmpty()) return 0;
        if (!puedeNotificar(app)) return 0;

        crearCanal(app);

        String titulo = dosis.size() == 1
                ? "Próxima dosis: " + dosis.get(0).getNombreVacuna()
                : dosis.size() + " dosis próximas";
        String texto = dosis.size() == 1
                ? dosis.get(0).getNombreMascota() + " · " + dosis.get(0).textoCuando()
                : "Toca para ver el detalle";

        NotificationCompat.InboxStyle estilo = new NotificationCompat.InboxStyle();
        for (DosisProxima d : dosis) {
            estilo.addLine(d.descripcion());
        }

        Intent abrir = new Intent(app, MainActivity.class);
        abrir.putExtra("id_usuario", idUsuario);
        abrir.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent contenido = PendingIntent.getActivity(app, 0, abrir,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(app, CANAL_ID)
                .setSmallIcon(R.drawable.icon_connotificacion)
                .setContentTitle(titulo)
                .setContentText(texto)
                .setStyle(estilo)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .setContentIntent(contenido);

        NotificationManagerCompat.from(app).notify(NOTIF_ID, builder.build());
        return dosis.size();
    }
}
