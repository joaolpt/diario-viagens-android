# ✈️ Meu Diário de Viagens

Aplicativo Android desenvolvido em **Java** e **XML** como trabalho da disciplina de **Programação III** do curso de **Sistemas de Informação — UEMG Passos**.

O aplicativo permite registrar memórias de viagens com foto, localização geográfica no mapa, observações e persistência local em banco de dados SQLite, além de emitir notificações locais a cada novo registro.

---

## 🚀 Funcionalidades Implementadas

* **CRUD Completo com SQLite (`SQLiteOpenHelper`):**
* **Câmera Nativa (`Intent` + `FileProvider`):** Captura de fotos diretamente pela câmera do dispositivo, salvamento em arquivo local seguro e exibição no `ImageView`.
* **GPS e Mapa Interativo (`LocationManager` + `osmdroid`):** Captura de latitude e longitude em tempo real e marcação dinâmica do ponto no mapa do OpenStreetMap (`GeoPoint` e `Marker`).
* **Notificações Locais (`NotificationCompat` + `NotificationChannel`):** Envio de notificação na barra de status ao salvar uma nova viagem, com suporte à permissão `POST_NOTIFICATIONS` (Android 13+) e `PendingIntent` para retorno ao aplicativo.
* **Gerenciamento de Permissões e Ciclo de Vida:** Solicitação em tempo de execução para Câmera, Localização e Notificações, com liberação adequada do GPS e do `MapView` nos métodos `onResume()` e `onPause()`.

---

## 🛠️ Tecnologias e Ferramentas

* **Linguagem:** Java
* **Interface:** XML (*Empty Views Activity*)
* **IDE:** Android Studio
* **SDK Mínimo:** API 23 (Android 6.0 Marshmallow)
* **Banco de Dados:** SQLite nativo
* **Mapas:** [osmdroid](https://github.com/osmdroid/osmdroid) (OpenStreetMap)

---

## 📂 Estrutura do Projeto

```text
app/src/main/java/br/com/uemg/prog3/diarioviagens/
├── dao/
│   ├── DBHelper.java              # Criação e versionamento do banco SQLite
│   └── ViagemDAO.java             # Operações CRUD (inserir, listar, atualizar, excluir)
├── model/
│   └── Viagem.java                # Classe modelo (Serializable)
├── MainActivity.java              # Tela inicial com listagem das viagens
└── CadastroViagemActivity.java    # Formulário, Câmera, GPS/Mapa e Notificação