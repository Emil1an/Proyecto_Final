package com.example.cocina;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class PerfilActivity extends AppCompatActivity {

    private TextView txtHistorial, txtNombreUsuario, txtEmailUsuario, txtDireccionUsuario;
    private FirebaseAuth mAuth;
    private Button btnLogin, btnRegister, btnEditar;
    private boolean fromSplash = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_perfil);

        mAuth = FirebaseAuth.getInstance();
        fromSplash = getIntent().getBooleanExtra("from_splash", false);

        txtHistorial = findViewById(R.id.txtHistorial);
        txtNombreUsuario = findViewById(R.id.txtNombreUsuario);
        txtEmailUsuario = findViewById(R.id.txtEmailUsuario);
        txtDireccionUsuario = findViewById(R.id.txtDireccionUsuario);
        
        ImageButton btnBack = findViewById(R.id.btnBackPerfil);
        Button btnBorrar = findViewById(R.id.btnBorrarHistorial);
        btnLogin = findViewById(R.id.btnLogin);
        btnRegister = findViewById(R.id.btnRegister);
        btnEditar = findViewById(R.id.btnEditarPerfil);

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (mAuth.getCurrentUser() != null || !fromSplash) {
                    finish();
                } else {
                    Toast.makeText(PerfilActivity.this, "Debes iniciar sesión para continuar", Toast.LENGTH_SHORT).show();
                }
            }
        });

        btnBack.setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        actualizarUI();
        cargarHistorial();

        btnBorrar.setOnClickListener(v -> {
            SharedPreferences prefs = getSharedPreferences("PedidosCocina", MODE_PRIVATE);
            prefs.edit().remove("historial").apply();
            txtHistorial.setText("Aún no tienes pedidos registrados.");
        });

        btnLogin.setOnClickListener(v -> {
            if (mAuth.getCurrentUser() == null) {
                mostrarDialogoLogin();
            } else {
                mAuth.signOut();
                Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show();
                actualizarUI();
            }
        });

        btnRegister.setOnClickListener(v -> mostrarDialogoRegistro());
        btnEditar.setOnClickListener(v -> mostrarDialogoEditar());
    }

    private void actualizarUI() {
        FirebaseUser user = mAuth.getCurrentUser();
        if (user != null) {
            SharedPreferences prefs = getSharedPreferences("PedidosCocina", MODE_PRIVATE);
            String nombre = prefs.getString("user_nombre", "Usuario");
            String direccion = prefs.getString("user_direccion", "Sin dirección registrada");

            txtNombreUsuario.setText(nombre);
            txtEmailUsuario.setText(user.getEmail());
            txtDireccionUsuario.setText(direccion);
            
            btnLogin.setText("Cerrar Sesión");
            btnLogin.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFD32F2F)); // Rojo
            btnRegister.setVisibility(View.GONE);
            btnEditar.setVisibility(View.VISIBLE);
        } else {
            txtNombreUsuario.setText("Usuario Invitado");
            txtEmailUsuario.setText("Inicia sesión para entrar");
            txtDireccionUsuario.setText("");
            
            btnLogin.setText("Iniciar Sesión");
            btnLogin.setBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFFFF9800)); // Naranja
            btnRegister.setVisibility(View.VISIBLE);
            btnEditar.setVisibility(View.GONE);
        }
    }

    private void mostrarDialogoLogin() {
        View view = getLayoutInflater().inflate(R.layout.dialog_auth, null);
        
        TextView title = view.findViewById(R.id.txtDialogTitle);
        TextView subtitle = view.findViewById(R.id.txtDialogSubtitle);
        EditText etEmail = view.findViewById(R.id.etEmail);
        EditText etPass = view.findViewById(R.id.etPassword);
        TextInputLayout tilNombre = view.findViewById(R.id.tilNombre);
        TextInputLayout tilDireccion = view.findViewById(R.id.tilDireccion);
        TextInputLayout tilEmail = view.findViewById(R.id.tilEmail);
        TextInputLayout tilPass = view.findViewById(R.id.tilPassword);

        title.setText("Iniciar Sesión");
        subtitle.setText("¡Qué bueno verte de nuevo!");
        tilNombre.setVisibility(View.GONE);
        tilDireccion.setVisibility(View.GONE);

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(view)
                .setPositiveButton("Entrar", null)
                .setNegativeButton("Cancelar", null)
                .create();

        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(0xFFFF9800);

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String password = etPass.getText().toString().trim();
            
            // Validaciones
            if (email.isEmpty()) {
                tilEmail.setError("Ingresa tu correo");
                return;
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.setError("Formato de correo inválido");
                return;
            } else {
                tilEmail.setError(null);
            }

            if (password.isEmpty()) {
                tilPass.setError("Ingresa tu contraseña");
                return;
            } else {
                tilPass.setError(null);
            }

            mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        Toast.makeText(this, "¡Bienvenido!", Toast.LENGTH_SHORT).show();
                        actualizarUI();
                        dialog.dismiss();
                        if (fromSplash) {
                            startActivity(new Intent(this, MainActivity.class));
                            finish();
                        }
                    } else {
                        String error = task.getException() != null ? task.getException().getMessage() : "Error desconocido";
                        Toast.makeText(this, "Error: Credenciales incorrectas", Toast.LENGTH_LONG).show();
                    }
                });
        });
    }

    private void mostrarDialogoRegistro() {
        View view = getLayoutInflater().inflate(R.layout.dialog_auth, null);

        TextView title = view.findViewById(R.id.txtDialogTitle);
        TextView subtitle = view.findViewById(R.id.txtDialogSubtitle);
        EditText etNombre = view.findViewById(R.id.etNombre);
        EditText etEmail = view.findViewById(R.id.etEmail);
        EditText etDireccion = view.findViewById(R.id.etDireccion);
        EditText etPass = view.findViewById(R.id.etPassword);
        
        TextInputLayout tilNombre = view.findViewById(R.id.tilNombre);
        TextInputLayout tilEmail = view.findViewById(R.id.tilEmail);
        TextInputLayout tilDireccion = view.findViewById(R.id.tilDireccion);
        TextInputLayout tilPass = view.findViewById(R.id.tilPassword);

        title.setText("Crear Cuenta");
        subtitle.setText("Únete a nuestra comunidad gourmet");

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(view)
                .setPositiveButton("Registrar", null)
                .setNegativeButton("Cancelar", null)
                .create();

        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(0xFFFF9800);

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String direccion = etDireccion.getText().toString().trim();
            String password = etPass.getText().toString().trim();
            
            // Validaciones de Registro
            boolean error = false;

            if (nombre.isEmpty()) {
                tilNombre.setError("Ingresa tu nombre");
                error = true;
            } else { tilNombre.setError(null); }

            if (email.isEmpty()) {
                tilEmail.setError("Ingresa un correo");
                error = true;
            } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
                tilEmail.setError("El correo no es válido");
                error = true;
            } else { tilEmail.setError(null); }

            if (direccion.isEmpty()) {
                tilDireccion.setError("Ingresa tu dirección");
                error = true;
            } else { tilDireccion.setError(null); }

            if (password.isEmpty()) {
                tilPass.setError("Ingresa una contraseña");
                error = true;
            } else if (password.length() < 6) {
                tilPass.setError("Mínimo 6 caracteres");
                error = true;
            } else { tilPass.setError(null); }

            if (error) return;

            mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        SharedPreferences prefs = getSharedPreferences("PedidosCocina", MODE_PRIVATE);
                        prefs.edit()
                            .putString("user_nombre", nombre)
                            .putString("user_direccion", direccion)
                            .apply();
                        actualizarUI();
                        Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                        if (fromSplash) {
                            startActivity(new Intent(this, MainActivity.class));
                            finish();
                        }
                    } else {
                        String errorMsg = task.getException() != null ? task.getException().getMessage() : "Error desconocido";
                        Toast.makeText(this, "Error: " + errorMsg, Toast.LENGTH_LONG).show();
                    }
                });
        });
    }

    private void mostrarDialogoEditar() {
        View view = getLayoutInflater().inflate(R.layout.dialog_auth, null);

        TextView title = view.findViewById(R.id.txtDialogTitle);
        TextView subtitle = view.findViewById(R.id.txtDialogSubtitle);
        EditText etNombre = view.findViewById(R.id.etNombre);
        EditText etEmail = view.findViewById(R.id.etEmail);
        EditText etDireccion = view.findViewById(R.id.etDireccion);
        TextInputLayout tilPassword = view.findViewById(R.id.tilPassword);
        TextInputLayout tilNombre = view.findViewById(R.id.tilNombre);
        TextInputLayout tilDireccion = view.findViewById(R.id.tilDireccion);
        
        title.setText("Editar Perfil");
        subtitle.setText("Actualiza tu información personal");
        tilPassword.setVisibility(View.GONE);
        etEmail.setEnabled(false);

        SharedPreferences prefs = getSharedPreferences("PedidosCocina", MODE_PRIVATE);
        etNombre.setText(prefs.getString("user_nombre", ""));
        etEmail.setText(mAuth.getCurrentUser() != null ? mAuth.getCurrentUser().getEmail() : "");
        etDireccion.setText(prefs.getString("user_direccion", ""));

        AlertDialog dialog = new MaterialAlertDialogBuilder(this)
                .setView(view)
                .setPositiveButton("Guardar", null)
                .setNegativeButton("Cancelar", null)
                .create();

        dialog.show();
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setTextColor(0xFFFF9800);

        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String nombre = etNombre.getText().toString().trim();
            String direccion = etDireccion.getText().toString().trim();

            if (nombre.isEmpty()) {
                tilNombre.setError("No puede estar vacío");
                return;
            }
            if (direccion.isEmpty()) {
                tilDireccion.setError("No puede estar vacío");
                return;
            }

            prefs.edit()
                .putString("user_nombre", nombre)
                .putString("user_direccion", direccion)
                .apply();
            actualizarUI();
            Toast.makeText(this, "Perfil actualizado", Toast.LENGTH_SHORT).show();
            dialog.dismiss();
        });
    }

    private void cargarHistorial() {
        SharedPreferences prefs = getSharedPreferences("PedidosCocina", MODE_PRIVATE);
        String historial = prefs.getString("historial", "");
        if (!historial.isEmpty()) {
            txtHistorial.setText(historial);
        } else {
            txtHistorial.setText("Aún no tienes pedidos registrados.");
        }
    }
}
