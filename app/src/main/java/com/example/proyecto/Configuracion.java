package com.example.proyecto;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.text.format.DateFormat;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Locale;

public class Configuracion extends AppCompatActivity {

    private DataBaseHelper dbHelper;
    private int idUsuarioActual;
    private TextView txtNombrePerfil, txtCorreoPerfil;
    private TextView txtValorAnticipacion, txtValorHoraAviso;
    private SwitchCompat swRecordatorios;

    private final ActivityResultLauncher<String> permisoNotificacionesLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (!concedido) {
                    Toast.makeText(this,
                            "Sin el permiso de notificaciones no podremos mostrarte los avisos",
                            Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_configuracion);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DataBaseHelper(this);
        idUsuarioActual = getIntent().getIntExtra("id_usuario", -1);

        txtNombrePerfil = findViewById(R.id.txtNombrePerfil);
        txtCorreoPerfil = findViewById(R.id.txtCorreoPerfil);
        cargarPerfil();

        // Cuenta
        findViewById(R.id.opcionEditarPerfil).setOnClickListener(v -> mostrarDialogoEditarPerfil());
        findViewById(R.id.opcionCambiarContrasena).setOnClickListener(v -> mostrarDialogoCambiarContrasena());

        // Preferencias (se guardan en SharedPreferences y controlan los recordatorios)
        SwitchCompat swNotificaciones = findViewById(R.id.swNotificaciones);
        swRecordatorios = findViewById(R.id.swRecordatorios);
        txtValorAnticipacion = findViewById(R.id.txtValorAnticipacion);
        txtValorHoraAviso = findViewById(R.id.txtValorHoraAviso);

        swNotificaciones.setChecked(Recordatorios.notificacionesActivas(this));
        swRecordatorios.setChecked(Recordatorios.recordatoriosActivos(this));

        swNotificaciones.setOnCheckedChangeListener((b, activo) -> {
            Recordatorios.guardarNotificaciones(this, activo);
            if (activo) pedirPermisoNotificaciones();
            actualizarEstadoAvisos();
        });
        swRecordatorios.setOnCheckedChangeListener((b, activo) -> {
            Recordatorios.guardarRecordatorios(this, activo);
            if (activo) pedirPermisoNotificaciones();
            actualizarEstadoAvisos();
        });

        findViewById(R.id.opcionAnticipacion).setOnClickListener(v -> mostrarDialogoAnticipacion());
        findViewById(R.id.opcionHoraAviso).setOnClickListener(v -> mostrarSelectorHora());

        actualizarValoresAviso();
        actualizarEstadoAvisos();

        // Datos y app
        findViewById(R.id.opcionCompartirApp).setOnClickListener(v -> compartirApp());
        findViewById(R.id.opcionBorrarDatos).setOnClickListener(v -> confirmarBorrarDatos());

        // Cerrar sesión
        Button btnCerrarSesion = findViewById(R.id.btnCerrarSesion);
        btnCerrarSesion.setOnClickListener(v -> confirmarCerrarSesion());
    }

    private void cargarPerfil() {
        String[] datos = dbHelper.obtenerDatosUsuario(idUsuarioActual);
        if (datos != null) {
            txtNombrePerfil.setText(datos[0]);
            txtCorreoPerfil.setText(datos[1]);
        }
    }

    private EditText crearCampo(String hint, int inputType) {
        EditText campo = new EditText(this);
        campo.setHint(hint);
        campo.setInputType(inputType);
        return campo;
    }

    private LinearLayout crearContenedor() {
        LinearLayout contenedor = new LinearLayout(this);
        contenedor.setOrientation(LinearLayout.VERTICAL);
        contenedor.setPadding(48, 16, 48, 0);
        return contenedor;
    }

    private void mostrarDialogoEditarPerfil() {
        String[] datos = dbHelper.obtenerDatosUsuario(idUsuarioActual);
        if (datos == null) return;

        EditText inputNombre = crearCampo("Tu nombre",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText inputCorreo = crearCampo("ejemplo@correo.com",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText inputDireccion = crearCampo("Dirección (opcional)",
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_POSTAL_ADDRESS);
        inputNombre.setText(datos[0]);
        inputCorreo.setText(datos[1]);
        inputDireccion.setText(datos[2]);

        LinearLayout contenedor = crearContenedor();
        contenedor.addView(inputNombre);
        contenedor.addView(inputCorreo);
        contenedor.addView(inputDireccion);

        AlertDialog dialogo = new AlertDialog.Builder(this)
                .setTitle("Editar perfil")
                .setView(contenedor)
                .setPositiveButton("Guardar", null)
                .setNegativeButton("Cancelar", null)
                .create();

        dialogo.setOnShowListener(d -> dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nombre = inputNombre.getText().toString().trim();
            String correo = inputCorreo.getText().toString().trim();
            String direccion = inputDireccion.getText().toString().trim();

            if (TextUtils.isEmpty(nombre)) {
                inputNombre.setError("Rellena este campo.");
                return;
            }
            if (!Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                inputCorreo.setError("Correo no válido");
                return;
            }

            if (dbHelper.actualizarPerfil(idUsuarioActual, nombre, correo, direccion)) {
                Toast.makeText(this, "Perfil actualizado", Toast.LENGTH_SHORT).show();
                cargarPerfil();
                setResult(RESULT_OK);
                dialogo.dismiss();
            } else {
                inputCorreo.setError("Este correo ya está registrado");
            }
        }));

        dialogo.show();
    }

    private void mostrarDialogoCambiarContrasena() {
        int tipoPassword = InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD;
        EditText inputActual = crearCampo("Contraseña actual", tipoPassword);
        EditText inputNueva = crearCampo("Nueva contraseña (mín. 6 caracteres)", tipoPassword);
        EditText inputConfirmar = crearCampo("Confirma la nueva contraseña", tipoPassword);

        LinearLayout contenedor = crearContenedor();
        contenedor.addView(inputActual);
        contenedor.addView(inputNueva);
        contenedor.addView(inputConfirmar);

        AlertDialog dialogo = new AlertDialog.Builder(this)
                .setTitle("Cambiar contraseña")
                .setView(contenedor)
                .setPositiveButton("Guardar", null)
                .setNegativeButton("Cancelar", null)
                .create();

        dialogo.setOnShowListener(d -> dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String actual = inputActual.getText().toString();
            String nueva = inputNueva.getText().toString();
            String confirmar = inputConfirmar.getText().toString();

            if (TextUtils.isEmpty(actual)) {
                inputActual.setError("Rellena este campo.");
                return;
            }
            if (nueva.length() < 6) {
                inputNueva.setError("Mínimo 6 caracteres");
                return;
            }
            if (!nueva.equals(confirmar)) {
                inputConfirmar.setError("Las contraseñas no coinciden");
                return;
            }

            if (dbHelper.cambiarContrasenaPorId(idUsuarioActual, actual, nueva)) {
                Toast.makeText(this, "Contraseña actualizada", Toast.LENGTH_SHORT).show();
                dialogo.dismiss();
            } else {
                inputActual.setError("Contraseña actual incorrecta");
            }
        }));

        dialogo.show();
    }

    // ===================== RECORDATORIOS =====================

    private void pedirPermisoNotificaciones() {
        if (Recordatorios.necesitaPedirPermiso(this)) {
            permisoNotificacionesLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }
    }

    /** Muestra los valores actuales (anticipación y hora) en las filas de Ajustes. */
    private void actualizarValoresAviso() {
        txtValorAnticipacion.setText(Recordatorios.textoDiasAntes(Recordatorios.diasAntes(this)));
        txtValorHoraAviso.setText(String.format(Locale.getDefault(), "%02d:%02d",
                Recordatorios.hora(this), Recordatorios.minuto(this)));
    }

    /**
     * "Recordatorios" depende de "Notificaciones"; la anticipación y la hora
     * solo tienen sentido si los avisos están activos, así que se atenúan si no.
     */
    private void actualizarEstadoAvisos() {
        swRecordatorios.setEnabled(Recordatorios.notificacionesActivas(this));
        boolean activos = Recordatorios.avisosDeDosisHabilitados(this);
        int[] filas = {R.id.opcionAnticipacion, R.id.opcionHoraAviso};
        for (int id : filas) {
            View fila = findViewById(id);
            fila.setEnabled(activos);
            fila.setAlpha(activos ? 1f : 0.5f);
        }
    }

    private void mostrarDialogoAnticipacion() {
        int[] opciones = Recordatorios.OPCIONES_DIAS;
        String[] etiquetas = new String[opciones.length];
        int actual = Recordatorios.diasAntes(this);
        int seleccion = 0;
        for (int i = 0; i < opciones.length; i++) {
            etiquetas[i] = Recordatorios.textoDiasAntes(opciones[i]);
            if (opciones[i] == actual) seleccion = i;
        }

        new AlertDialog.Builder(this)
                .setTitle("Avisarme")
                .setSingleChoiceItems(etiquetas, seleccion, (dialogo, cual) -> {
                    Recordatorios.guardarDiasAntes(this, opciones[cual]);
                    actualizarValoresAviso();
                    dialogo.dismiss();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarSelectorHora() {
        new TimePickerDialog(this, (vista, hora, minuto) -> {
            Recordatorios.guardarHora(this, hora, minuto);
            actualizarValoresAviso();
            Toast.makeText(this,
                    String.format(Locale.getDefault(), "Te avisaremos a las %02d:%02d", hora, minuto),
                    Toast.LENGTH_SHORT).show();
        }, Recordatorios.hora(this), Recordatorios.minuto(this), DateFormat.is24HourFormat(this)).show();
    }

    private void compartirApp() {
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT,
                "Estoy usando Mi Huellita para llevar la cartilla de vacunación de mis mascotas. ¡Pruébala!");
        startActivity(Intent.createChooser(intent, "Compartir Mi Huellita"));
    }

    private void confirmarBorrarDatos() {
        new AlertDialog.Builder(this)
                .setTitle("Borrar mis datos")
                .setMessage("Se eliminarán todas tus mascotas y sus cartillas. Esta acción no se puede deshacer.")
                .setPositiveButton("Borrar", (d, w) -> {
                    int borradas = dbHelper.borrarMascotasUsuario(idUsuarioActual);
                    Toast.makeText(this,
                            borradas + (borradas == 1 ? " mascota eliminada" : " mascotas eliminadas"),
                            Toast.LENGTH_SHORT).show();
                    setResult(RESULT_OK);
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmarCerrarSesion() {
        new AlertDialog.Builder(this)
                .setTitle("Cerrar sesión")
                .setMessage("¿Seguro que quieres salir de tu cuenta?")
                .setPositiveButton("Cerrar sesión", (d, w) -> {
                    // Borra la sesión guardada por "Recordarme"
                    getSharedPreferences(InicioSesion.PREFS_SESION, MODE_PRIVATE)
                            .edit().remove(InicioSesion.KEY_ID_USUARIO).apply();
                    // Sin sesión no hay avisos: se cancela la alarma de recordatorios
                    Recordatorios.limpiarUsuarioAvisos(this);

                    // Regresa al login y limpia la pila de pantallas
                    Intent intent = new Intent(this, InicioSesion.class);
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}
