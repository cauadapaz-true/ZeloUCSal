package br.edu.aula.ocorrencias;

import android.content.Context;
import android.graphics.Bitmap;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import java.util.List;

public class OcorrenciaAdapter extends ArrayAdapter<Ocorrencia> {

    public OcorrenciaAdapter(Context context, List<Ocorrencia> ocorrencias) {
        super(context, 0, ocorrencias);
    }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_ocorrencia, parent, false);
        }

        Ocorrencia o = getItem(position);
        if (o == null) return convertView;

        ImageView imgMiniatura = convertView.findViewById(R.id.imgMiniatura);
        TextView txtTituloItem = convertView.findViewById(R.id.txtTituloItem);
        TextView txtDetalhes = convertView.findViewById(R.id.txtDetalhes);
        TextView txtStatus = convertView.findViewById(R.id.txtStatus);
        TextView txtData = convertView.findViewById(R.id.txtData);

        txtTituloItem.setText(o.getTitulo());
        txtDetalhes.setText(o.getCategoria() + " • " + o.getLocalizacao());
        txtStatus.setText(o.getStatus());
        txtData.setText(o.getDataCriacao());
        aplicarEstiloStatus(txtStatus, o.getStatus());

        Bitmap miniatura = null;
        if (o.temFoto()) {
            miniatura = ImagemUtil.carregar(o.getCaminhoFoto(), 120);
        }
        if (miniatura != null) {
            imgMiniatura.setImageBitmap(miniatura);
        } else {
            imgMiniatura.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        return convertView;
    }

    private void aplicarEstiloStatus(TextView txtStatus, String status) {
        int fundo;
        int cor;
        if (Ocorrencia.STATUS_RESOLVIDA.equals(status)) {
            fundo = R.drawable.bg_status_resolvida;
            cor = R.color.status_resolvida;
        } else if (Ocorrencia.STATUS_ANDAMENTO.equals(status)) {
            fundo = R.drawable.bg_status_andamento;
            cor = R.color.status_andamento;
        } else {
            fundo = R.drawable.bg_status_aberta;
            cor = R.color.status_aberta;
        }
        txtStatus.setBackgroundResource(fundo);
        txtStatus.setTextColor(ContextCompat.getColor(getContext(), cor));
    }
}
