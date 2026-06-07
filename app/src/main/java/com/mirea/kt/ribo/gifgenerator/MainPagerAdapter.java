package com.mirea.kt.ribo.gifgenerator;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class MainPagerAdapter extends FragmentStateAdapter {

    private static final int TAB_COUNT = 2;
    private static final int TAB_SEARCH = 0;
    private static final int TAB_FAVORITES = 1;

    public MainPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        if (position == TAB_FAVORITES) {
            return new FavoritesFragment();
        }
        return new SearchFragment();
    }

    @Override
    public int getItemCount() {
        return TAB_COUNT;
    }
}