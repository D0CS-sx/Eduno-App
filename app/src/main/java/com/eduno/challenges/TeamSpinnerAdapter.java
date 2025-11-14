package com.eduno.challenges;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import com.eduno.R;
import com.eduno.chat.Team;
import java.util.List;

public class TeamSpinnerAdapter extends ArrayAdapter<Team> {
    private final List<Team> teams;

    public TeamSpinnerAdapter(Context context, List<Team> teams) {
        super(context, android.R.layout.simple_spinner_item, teams);
        this.teams = teams;
        setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(android.R.layout.simple_spinner_item, parent, false);
        }

        TextView textView = convertView.findViewById(android.R.id.text1);
        Team team = getItem(position);
        if (team != null) {
            textView.setText(team.getName());
        }

        return convertView;
    }

    @Override
    public View getDropDownView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(android.R.layout.simple_spinner_dropdown_item, parent, false);
        }

        TextView textView = convertView.findViewById(android.R.id.text1);
        Team team = getItem(position);
        if (team != null) {
            String memberInfo = "";
            if (team.getMembers() != null) {
                memberInfo = " (" + team.getMembers().size() + " members)";
            }
            textView.setText(team.getName() + memberInfo);
        }

        return convertView;
    }

    @Override
    public int getCount() {
        return teams != null ? teams.size() : 0;
    }

    @Override
    public Team getItem(int position) {
        return teams != null && position < teams.size() ? teams.get(position) : null;
    }

    @Override
    public long getItemId(int position) {
        return position;
    }
}