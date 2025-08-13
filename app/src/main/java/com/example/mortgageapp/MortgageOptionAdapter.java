package com.example.mortgageapp;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class MortgageOptionAdapter extends RecyclerView.Adapter<MortgageOptionAdapter.MortgageOptionViewHolder> {

    private List<MortgageOption> mortgageOptions;
    private OnItemDeleteListener onItemDeleteListener;

    public interface OnItemDeleteListener {
        void onDeleteClick(long mortgageId, int position);
    }

    public MortgageOptionAdapter(List<MortgageOption> mortgageOptions, OnItemDeleteListener listener) {
        this.mortgageOptions = mortgageOptions;
        this.onItemDeleteListener = listener;
    }

    @NonNull
    @Override
    public MortgageOptionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.list_item_mortgage_option, parent, false);
        return new MortgageOptionViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MortgageOptionViewHolder holder, int position) {
        MortgageOption option = mortgageOptions.get(position);

        NumberFormat currencyFormat = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("en-IN"));
        currencyFormat.setMaximumFractionDigits(0);

        holder.tvBorrowAmount.setText(String.format("Borrow Amount: %s", currencyFormat.format(option.getBorrowAmount())));
        holder.tvDepositAmount.setText(String.format("Deposit Amount: %s", currencyFormat.format(option.getDepositAmount())));
        holder.tvMortgageYears.setText(String.format("Years: %d", option.getMortgageYears()));
        holder.tvMonthlyPayment.setText(String.format("Monthly Payment: %s", currencyFormat.format(option.getMonthlyPayment())));
        holder.tvTotalPaid.setText(String.format("Total Paid: %s", currencyFormat.format(option.getTotalPaid())));
        holder.tvInterestRateUsed.setText(String.format("Interest Rate: %.2f%%", option.getInterestRateUsed()));

        holder.btnDeleteOption.setOnClickListener(v -> {
            if (onItemDeleteListener != null) {
                onItemDeleteListener.onDeleteClick(option.getId(), position);
            }
        });
    }

    @Override
    public int getItemCount() {
        return mortgageOptions.size();
    }

    public void setMortgageOptions(List<MortgageOption> newOptions) {
        this.mortgageOptions = newOptions;
        notifyDataSetChanged();
    }

    static class MortgageOptionViewHolder extends RecyclerView.ViewHolder {
        TextView tvBorrowAmount, tvDepositAmount, tvMortgageYears, tvMonthlyPayment, tvTotalPaid, tvInterestRateUsed;
        Button btnDeleteOption;

        public MortgageOptionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBorrowAmount = itemView.findViewById(R.id.tv_borrow_amount);
            tvDepositAmount = itemView.findViewById(R.id.tv_deposit_amount);
            tvMortgageYears = itemView.findViewById(R.id.tv_mortgage_years);
            tvMonthlyPayment = itemView.findViewById(R.id.tv_monthly_payment);
            tvTotalPaid = itemView.findViewById(R.id.tv_total_paid);
            tvInterestRateUsed = itemView.findViewById(R.id.tv_interest_rate_used);
            btnDeleteOption = itemView.findViewById(R.id.btn_delete_option);
        }
    }
}
