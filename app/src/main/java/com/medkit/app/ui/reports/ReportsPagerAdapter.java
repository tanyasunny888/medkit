package com.medkit.app.ui.reports;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class ReportsPagerAdapter extends FragmentStateAdapter {
    public ReportsPagerAdapter(@NonNull FragmentActivity fa) { super(fa); }
    @NonNull @Override public Fragment createFragment(int position) {
        return position == 0 ? new StockReportFragment() : new ToBuyReportFragment();
    }
    @Override public int getItemCount() { return 2; }
}
