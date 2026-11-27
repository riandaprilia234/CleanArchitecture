package com.rianda.presensirfid.dosen;

public class MataKuliahAdapter extends RecyclerView.Adapter<MataKuliahAdapter.VH> {

    public interface Listener {
        void onKlik(MataKuliah mk);
        void onEdit(MataKuliah mk);
        void onHapus(MataKuliah mk);
    }

    private final List<MataKuliah> data;
    private final Listener listener;

    public MataKuliahAdapter(List<MataKuliah> data, Listener listener) {
        this.data = data;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_matakuliah, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        MataKuliah mk = data.get(position);
        h.tvNama.setText(mk.nama);
        h.tvInfo.setText("Kode: " + mk.kode + "  •  Ruang: " + mk.ruangan);
        h.itemView.setOnClickListener(v -> listener.onKlik(mk));
        h.btnEdit.setOnClickListener(v -> listener.onEdit(mk));
        h.btnHapus.setOnClickListener(v -> listener.onHapus(mk));
    }

    @Override
    public int getItemCount() {
        return data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        final TextView tvNama, tvInfo;
        final Button btnEdit, btnHapus;

        VH(View v) {
            super(v);
            tvNama = v.findViewById(R.id.tvNamaMk);
            tvInfo = v.findViewById(R.id.tvInfoMk);
            btnEdit = v.findViewById(R.id.btnEditMk);
            btnHapus = v.findViewById(R.id.btnHapusMk);
        }
    }
}