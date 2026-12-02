package com.example.proyecto;

import android.Manifest;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private int idUsuarioActual = -1;
    private ImageView ivCampana;

    private DataBaseHelper dbHelper;
    private RecyclerView rvMascotas;
    private TextView txtSaludo;

    private final ActivityResultLauncher<Intent> agregarMascotaLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    cargarCartillasMascotas();
                    actualizarCampana();
                }
            });

    private final ActivityResultLauncher<Intent> configuracionLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    mostrarSaludo();
                    cargarCartillasMascotas();
                    actualizarCampana();
                }
            });

    private final ActivityResultLauncher<Intent> detalleMascotaLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK) {
                    cargarCartillasMascotas();
                    actualizarCampana();
                }
            });

    private final ActivityResultLauncher<String> permisoNotificacionesLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedido -> {
                if (concedido) {
                    Recordatorios.reprogramar(this);
                } else {
                    Toast.makeText(this,
                            "Sin el permiso de notificaciones no podremos avisarte de las próximas dosis",
                            Toast.LENGTH_LONG).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        idUsuarioActual = getIntent().getIntExtra("id_usuario", -1);
        if (idUsuarioActual <= 0) {
            startActivity(new Intent(this, InicioSesion.class));
            finish();
            return;
        }

        WindowCompat.enableEdgeToEdge(getWindow());
        setContentView(R.layout.activity_main);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (View v, WindowInsetsCompat insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView txtFecha = findViewById(R.id.txtFecha);
        Locale localeEs = new Locale("es", "MX");
        Calendar calendar = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE d 'de' MMMM 'del' yyyy", localeEs);
        String fechaRaw = sdf.format(calendar.getTime());
        String fechaFormateada = fechaRaw.substring(0, 1).toUpperCase(localeEs) + fechaRaw.substring(1);
        txtFecha.setText(fechaFormateada);

        dbHelper = new DataBaseHelper(this);
        txtSaludo = findViewById(R.id.txtSaludo);
        mostrarSaludo();

        rvMascotas = findViewById(R.id.rvMascotas);
        rvMascotas.setLayoutManager(new LinearLayoutManager(this));
        cargarCartillasMascotas();

        Recordatorios.crearCanal(this);
        Recordatorios.guardarUsuarioAvisos(this, idUsuarioActual);
        if (Recordatorios.avisosDeDosisHabilitados(this) && Recordatorios.necesitaPedirPermiso(this)) {
            permisoNotificacionesLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
        }

        ImageView ivAjustes = findViewById(R.id.ivAjustes);
        ivCampana = findViewById(R.id.ivCampana);
        actualizarCampana();

        ivAjustes.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, Configuracion.class);
            intent.putExtra("id_usuario", idUsuarioActual);
            configuracionLauncher.launch(intent);
        });

        ivCampana.setOnClickListener(v -> mostrarDosisProximas());

        LinearLayout btnNavInicio = findViewById(R.id.btnNavInicio);
        LinearLayout btnNavAgregar = findViewById(R.id.btnNavAgregar);
        LinearLayout btnNavCuenta = findViewById(R.id.btnNavCuenta);

        btnNavInicio.setOnClickListener(v -> cargarCartillasMascotas());

        btnNavAgregar.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AgregarMascota.class);
            intent.putExtra("id_usuario", idUsuarioActual);
            agregarMascotaLauncher.launch(intent);
        });

        btnNavCuenta.setOnClickListener(v -> ivAjustes.performClick());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (idUsuarioActual > 0 && dbHelper != null) {
            cargarCartillasMascotas();
            actualizarCampana();
        }
    }

    private void actualizarCampana() {
        List<DosisProxima> pendientes =
                dbHelper.obtenerDosisProximas(idUsuarioActual, Recordatorios.diasAntes(this));
        ivCampana.setImageResource(pendientes.isEmpty()
                ? R.drawable.icon_sinnotificacion
                : R.drawable.icon_connotificacion);
    }

    private void mostrarDosisProximas() {
        List<DosisProxima> pendientes =
                dbHelper.obtenerDosisProximas(idUsuarioActual, Recordatorios.diasAntes(this));

        if (pendientes.isEmpty()) {
            new AlertDialog.Builder(this)
                    .setTitle("Próximas dosis")
                    .setMessage("No tienes dosis pendientes en los próximos "
                            + Recordatorios.diasAntes(this) + " días.")
                    .setPositiveButton("Entendido", null)
                    .show();
            return;
        }

        String[] lineas = new String[pendientes.size()];
        for (int i = 0; i < lineas.length; i++) {
            lineas[i] = pendientes.get(i).descripcion();
        }

        new AlertDialog.Builder(this)
                .setTitle("Próximas dosis")
                .setItems(lineas, (dialogo, cual) -> {
                    Intent intent = new Intent(MainActivity.this, DetalleMascota.class);
                    intent.putExtra("id_mascota", pendientes.get(cual).getIdMascota());
                    intent.putExtra("id_usuario", idUsuarioActual);
                    detalleMascotaLauncher.launch(intent);
                })
                .setNegativeButton("Cerrar", null)
                .show();
    }

    private void mostrarSaludo() {
        String nombreUsuario = dbHelper.obtenerNombreUsuario(idUsuarioActual);
        if (nombreUsuario != null && !nombreUsuario.trim().isEmpty()) {
            txtSaludo.setText("Hola @" + nombreUsuario);
        } else {
            txtSaludo.setText("Hola @Usuario");
        }
    }

    private void cargarCartillasMascotas() {
        List<MascotaCartilla> cartillas = dbHelper.obtenerCartillasPorUsuario(idUsuarioActual);
        MascotaCartillaAdapter adapter = new MascotaCartillaAdapter(cartillas, mascota -> {
            Intent intent = new Intent(MainActivity.this, DetalleMascota.class);
            intent.putExtra("id_mascota", mascota.getIdMascota());
            intent.putExtra("id_usuario", idUsuarioActual);
            detalleMascotaLauncher.launch(intent);
        });
        rvMascotas.setAdapter(adapter);
    }
}