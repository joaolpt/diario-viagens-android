package br.com.uemg.prog3.diarioviagens;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.osmdroid.config.Configuration;
import org.osmdroid.tileprovider.tilesource.TileSourceFactory;
import org.osmdroid.util.GeoPoint;
import org.osmdroid.views.MapView;
import org.osmdroid.views.overlay.Marker;

import java.io.File;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import br.com.uemg.prog3.diarioviagens.dao.ViagemDAO;
import br.com.uemg.prog3.diarioviagens.model.Viagem;

public class CadastroViagemActivity extends AppCompatActivity {

    private static final String CHANNEL_ID = "canal_diario_viagens";

    private EditText edtTitulo, edtData, edtObservacoes;
    private Button btnTirarFoto, btnCapturarGps, btnSalvar, btnExcluir;
    private ImageView imgFoto;
    private TextView txtCoordenadas;
    private MapView mapView;

    private ViagemDAO viagemDAO;
    private Viagem viagemAtual;

    private String fotoPathAtual = "";
    private Uri fotoUriAtual;
    private double latitudeAtual = 0.0;
    private double longitudeAtual = 0.0;

    private LocationManager locationManager;
    private LocationListener locationListener;

    // Launcher para permissão da Câmera
    private final ActivityResultLauncher<String> permissaoCameraLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedida -> {
                if (concedida) {
                    abrirCamera();
                } else {
                    Toast.makeText(this, "Permissão de câmera negada.", Toast.LENGTH_SHORT).show();
                }
            });

    // Launcher para resultado da Câmera
    private final ActivityResultLauncher<Uri> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.TakePicture(), sucesso -> {
                if (sucesso && fotoPathAtual != null && !fotoPathAtual.isEmpty()) {
                    exibirFoto(fotoPathAtual);
                    Toast.makeText(this, "Foto capturada!", Toast.LENGTH_SHORT).show();
                }
            });

    // Launcher para permissão de Localização (GPS)
    private final ActivityResultLauncher<String> permissaoGpsLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedida -> {
                if (concedida) {
                    capturarLocalizacaoGps();
                } else {
                    Toast.makeText(this, "Permissão de GPS negada.", Toast.LENGTH_SHORT).show();
                }
            });

    // Launcher para permissão de Notificação (Android 13+)
    private final ActivityResultLauncher<String> permissaoNotificacaoLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), concedida -> {
                // Permissão tratada; se concedida, as próximas notificações serão exibidas
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Obrigatório para o osmdroid carregar os mapas do OpenStreetMap
        Configuration.getInstance().setUserAgentValue(getPackageName());

        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_cadastro_viagem);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // 1. Vincular componentes XML
        edtTitulo = findViewById(R.id.edtTitulo);
        edtData = findViewById(R.id.edtData);
        edtObservacoes = findViewById(R.id.edtObservacoes);
        btnTirarFoto = findViewById(R.id.btnTirarFoto);
        imgFoto = findViewById(R.id.imgFoto);
        btnCapturarGps = findViewById(R.id.btnCapturarGps);
        txtCoordenadas = findViewById(R.id.txtCoordenadas);
        mapView = findViewById(R.id.mapView);
        btnSalvar = findViewById(R.id.btnSalvar);
        btnExcluir = findViewById(R.id.btnExcluir);

        viagemDAO = new ViagemDAO(this);
        locationManager = (LocationManager) getSystemService(Context.LOCATION_SERVICE);

        // 2. Criar canal de notificação e pedir permissão no Android 13+
        criarCanalNotificacao();
        solicitarPermissaoNotificacao();

        // 3. Configurar mapa osmdroid
        configurarMapa();

        // 4. Verificar se é edição ou novo cadastro
        if (getIntent().hasExtra("viagem")) {
            viagemAtual = (Viagem) getIntent().getSerializableExtra("viagem");
            preencherCamposParaEdicao();
        } else {
            String dataHoje = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(new Date());
            edtData.setText(dataHoje);
        }

        // 5. Eventos dos botões
        btnTirarFoto.setOnClickListener(v -> verificarPermissaoEAbrirCamera());
        btnCapturarGps.setOnClickListener(v -> verificarPermissaoECapturarGps());
        btnSalvar.setOnClickListener(v -> salvarViagem());
        btnExcluir.setOnClickListener(v -> confirmarExclusao());
    }

    private void criarCanalNotificacao() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence nome = "Diário de Viagens";
            String descricao = "Notificações de registros salvos no Diário de Viagens";
            int importancia = NotificationManager.IMPORTANCE_DEFAULT;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, nome, importancia);
            channel.setDescription(descricao);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }
    }

    private void solicitarPermissaoNotificacao() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                permissaoNotificacaoLauncher.launch(Manifest.permission.POST_NOTIFICATIONS);
            }
        }
    }

    private void enviarNotificacao(String tituloViagem, String dataViagem) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Intent intent = new Intent(this, MainActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this,
                0,
                intent,
                PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_map)
                .setContentTitle("Viagem registrada!")
                .setContentText(tituloViagem + " (" + dataViagem + ") salva no seu diário.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(this);
        notificationManager.notify((int) System.currentTimeMillis(), builder.build());
    }

    private void configurarMapa() {
        mapView.setTileSource(TileSourceFactory.MAPNIK);
        mapView.setMultiTouchControls(true);
        mapView.getController().setZoom(15.0);

        // Ponto inicial padrão (Passos - MG) antes de capturar o GPS
        GeoPoint pontoInicial = new GeoPoint(-20.7189, -46.6097);
        mapView.getController().setCenter(pontoInicial);
    }

    private void atualizarMapaComMarcador(double lat, double lon, String tituloMarcador) {
        GeoPoint ponto = new GeoPoint(lat, lon);
        mapView.getOverlays().clear();

        Marker marcador = new Marker(mapView);
        marcador.setPosition(ponto);
        marcador.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM);
        marcador.setTitle(tituloMarcador.isEmpty() ? "Local da Viagem" : tituloMarcador);

        mapView.getOverlays().add(marcador);
        mapView.getController().setZoom(16.0);
        mapView.getController().animateTo(ponto);
        mapView.invalidate();
    }

    private void verificarPermissaoECapturarGps() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                == PackageManager.PERMISSION_GRANTED) {
            capturarLocalizacaoGps();
        } else {
            permissaoGpsLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION);
        }
    }

    private void capturarLocalizacaoGps() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Toast.makeText(this, "Buscando localização GPS...", Toast.LENGTH_SHORT).show();

        Location ultimaLocalizacao = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
        if (ultimaLocalizacao == null) {
            ultimaLocalizacao = locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
        }

        if (ultimaLocalizacao != null) {
            aplicarLocalizacao(ultimaLocalizacao);
        }

        locationListener = new LocationListener() {
            @Override
            public void onLocationChanged(@NonNull Location location) {
                aplicarLocalizacao(location);
                locationManager.removeUpdates(this);
            }
        };

        if (locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 1, locationListener);
        } else if (locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) {
            locationManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER, 1000, 1, locationListener);
        } else {
            Toast.makeText(this, "Ative o GPS do aparelho.", Toast.LENGTH_LONG).show();
        }
    }

    private void aplicarLocalizacao(Location location) {
        latitudeAtual = location.getLatitude();
        longitudeAtual = location.getLongitude();

        txtCoordenadas.setText(String.format(Locale.US, "Lat: %.5f | Lon: %.5f", latitudeAtual, longitudeAtual));
        atualizarMapaComMarcador(latitudeAtual, longitudeAtual, edtTitulo.getText().toString().trim());
    }

    private void preencherCamposParaEdicao() {
        if (viagemAtual == null) return;

        edtTitulo.setText(viagemAtual.getTitulo());
        edtData.setText(viagemAtual.getData());
        edtObservacoes.setText(viagemAtual.getObservacoes());

        fotoPathAtual = viagemAtual.getFotoPath() != null ? viagemAtual.getFotoPath() : "";
        if (!fotoPathAtual.isEmpty()) {
            exibirFoto(fotoPathAtual);
        }

        latitudeAtual = viagemAtual.getLatitude();
        longitudeAtual = viagemAtual.getLongitude();
        if (latitudeAtual != 0.0 || longitudeAtual != 0.0) {
            txtCoordenadas.setText(String.format(Locale.US, "Lat: %.5f | Lon: %.5f", latitudeAtual, longitudeAtual));
            atualizarMapaComMarcador(latitudeAtual, longitudeAtual, viagemAtual.getTitulo());
        }

        btnExcluir.setVisibility(View.VISIBLE);
    }

    private void verificarPermissaoEAbrirCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            abrirCamera();
        } else {
            permissaoCameraLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void abrirCamera() {
        try {
            File arquivoFoto = criarArquivoImagem();
            fotoPathAtual = arquivoFoto.getAbsolutePath();
            fotoUriAtual = FileProvider.getUriForFile(
                    this,
                    getPackageName() + ".fileprovider",
                    arquivoFoto
            );
            cameraLauncher.launch(fotoUriAtual);
        } catch (IOException e) {
            Toast.makeText(this, "Erro ao criar arquivo de foto: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    private File criarArquivoImagem() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String nomeArquivo = "VIAGEM_" + timeStamp + "_";
        File diretorio = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(nomeArquivo, ".jpg", diretorio);
    }

    private void exibirFoto(String caminho) {
        File arquivo = new File(caminho);
        if (arquivo.exists()) {
            Bitmap bitmap = BitmapFactory.decodeFile(caminho);
            imgFoto.setImageBitmap(bitmap);
        }
    }

    private void salvarViagem() {
        String titulo = edtTitulo.getText().toString().trim();
        String data = edtData.getText().toString().trim();
        String observacoes = edtObservacoes.getText().toString().trim();

        if (titulo.isEmpty()) {
            edtTitulo.setError("Informe o local visitado");
            edtTitulo.requestFocus();
            return;
        }

        if (viagemAtual == null) {
            Viagem nova = new Viagem();
            nova.setTitulo(titulo);
            nova.setData(data);
            nova.setObservacoes(observacoes);
            nova.setFotoPath(fotoPathAtual);
            nova.setLatitude(latitudeAtual);
            nova.setLongitude(longitudeAtual);

            viagemDAO.inserir(nova);
            enviarNotificacao(titulo, data);
            Toast.makeText(this, "Viagem salva com sucesso!", Toast.LENGTH_SHORT).show();
        } else {
            viagemAtual.setTitulo(titulo);
            viagemAtual.setData(data);
            viagemAtual.setObservacoes(observacoes);
            viagemAtual.setFotoPath(fotoPathAtual);
            viagemAtual.setLatitude(latitudeAtual);
            viagemAtual.setLongitude(longitudeAtual);

            viagemDAO.atualizar(viagemAtual);
            Toast.makeText(this, "Viagem atualizada!", Toast.LENGTH_SHORT).show();
        }

        finish();
    }

    private void confirmarExclusao() {
        if (viagemAtual == null) return;

        new AlertDialog.Builder(this)
                .setTitle("Excluir Viagem")
                .setMessage("Deseja excluir \"" + viagemAtual.getTitulo() + "\"?")
                .setPositiveButton("Excluir", (dialog, which) -> {
                    viagemDAO.excluir(viagemAtual.getId());
                    Toast.makeText(this, "Viagem excluída!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (mapView != null) {
            mapView.onResume();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (mapView != null) {
            mapView.onPause();
        }
        if (locationManager != null && locationListener != null) {
            locationManager.removeUpdates(locationListener);
        }
    }
}