package com.example.esilioleitor.recognizer;

import android.content.Context;
import android.util.Log;

import com.acrcloud.rec.ACRCloudClient;
import com.acrcloud.rec.ACRCloudConfig;
import com.acrcloud.rec.ACRCloudResult;
import com.acrcloud.rec.IACRCloudListener;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

public class AcrCloudRecognizer implements IACRCloudListener {

    private static final String TAG = "AcrCloudRecognizer";

    private ACRCloudClient acrCloudClient;
    private RecognitionListener listener;
    private boolean isRecognizing = false;

    public interface RecognitionListener {
        void onResult(String title, String artist);
        void onError(String message);
    }

    public AcrCloudRecognizer(Context context, String host, String accessKey, String accessSecret, RecognitionListener listener) {
        this.listener = listener;

        ACRCloudConfig acrCloudConfig = new ACRCloudConfig();
        acrCloudConfig.context = context;
        acrCloudConfig.host = host;
        acrCloudConfig.accessKey = accessKey;
        acrCloudConfig.accessSecret = accessSecret;
        acrCloudConfig.acrcloudListener = this;
        acrCloudConfig.recMode = ACRCloudConfig.ACRCloudRecMode.REC_MODE_REMOTE;
        
        this.acrCloudClient = new ACRCloudClient();
        this.acrCloudClient.initWithConfig(acrCloudConfig);
    }

    public void start() {
        if (!isRecognizing) {
            if (acrCloudClient.startRecognize()) {
                isRecognizing = true;
                Log.d(TAG, "Iniciando reconhecimento...");
            } else {
                Log.e(TAG, "Erro ao iniciar reconhecimento.");
                listener.onError("Erro ao iniciar o microfone.");
            }
        }
    }

    public void stop() {
        if (isRecognizing) {
            // Método corrigido para parar o reconhecimento
            acrCloudClient.cancel();
            isRecognizing = false;
            Log.d(TAG, "Reconhecimento parado.");
        }
    }

    public void release() {
        if (acrCloudClient != null) {
            acrCloudClient.release();
            acrCloudClient = null;
        }
    }

    // Método onResult corrigido para usar ACRCloudResult
    @Override
    public void onResult(ACRCloudResult acrResult) {
        isRecognizing = false;
        String result = acrResult.getResult();
        Log.d(TAG, "Resultado recebido: " + result);

        try {
            JSONObject jsonResult = new JSONObject(result);
            String statusMsg = jsonResult.getJSONObject("status").getString("msg");

            if (statusMsg.equals("Success")) {
                JSONArray music = jsonResult.getJSONObject("metadata").getJSONArray("music");
                if (music.length() > 0) {
                    JSONObject track = music.getJSONObject(0);
                    String title = track.getString("title");
                    String artist = track.getJSONArray("artists").getJSONObject(0).getString("name");
                    listener.onResult(title, artist);
                } else {
                    listener.onResult("Nenhuma música encontrada", "");
                }
            } else {
                listener.onError("Erro no reconhecimento: " + statusMsg);
            }
        } catch (JSONException e) {
            Log.e(TAG, "Erro ao processar JSON", e);
            listener.onError("Erro ao processar a resposta do servidor.");
        }
    }

    @Override
    public void onVolumeChanged(double volume) {
        // Não precisamos de implementar isto
    }
}
