package com.dronecommands;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;

public class SimpleRunFragment extends Fragment {

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.simple_run_fragment, container
                , false
        );
    }


    @Override
    public void onViewCreated(@NonNull final View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        final Button btnClockwise = view.findViewById(R.id.btn_clockwise);
//        btnClockwise.setText(R.string.btn_conn);
        btnClockwise.setClickable(false);
        btnClockwise.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendMessage("cw 360");
            }
        });

        final Button btnLand = view.findViewById(R.id.btn_land);
//        btnLand.setText(R.string.btn_land);
        btnLand.setClickable(false);
        btnLand.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendMessage("land");
            }
        });

        final Button btnTakeOff = view.findViewById(R.id.btn_take_off);
//        btnTakeOff.setText(R.string.btn_take_off);
        btnTakeOff.setClickable(false);
        btnTakeOff.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendMessage("takeoff");
            }
        });

        Button btnConnect = view.findViewById(R.id.btn_connect);
//        btnConnect.setText(R.string.btn_connect);
        btnConnect.setOnClickListener(v -> {
            sendMessage("command");
            btnTakeOff.setClickable(true);
            btnClockwise.setClickable(true);
            btnLand.setClickable(true);
        });

        // Battery Check Button
        Button btnBattery = view.findViewById(R.id.btn_battery);
//        btnBattery.setText(R.string.btn_battery);
        btnBattery.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkBattery(view); // Now 'view' is accessible here
            }
        });
    }

    private void checkBattery(final View view) {
        Thread thread = new Thread(new Runnable() {
            String batteryStatus;

            @Override
            public void run() {
                DatagramSocket ds = null;
                try {
                    // Attempt to create a DatagramSocket
                    ds = new DatagramSocket();
                    InetAddress serverAddr = InetAddress.getByName("192.168.10.1");

                    // Send "battery?" message
                    String message = "battery?";
                    DatagramPacket dp = new DatagramPacket(message.getBytes(), message.length(), serverAddr, 8889);
                    Log.d("BatteryStatus", "Sending battery query: " + message);
                    ds.send(dp);

                    // Receive the response from the drone
                    byte[] buffer = new byte[1000];
                    dp = new DatagramPacket(buffer, buffer.length);
                    ds.receive(dp);  // This will block until a response is received
                    batteryStatus = new String(dp.getData(), 0, dp.getLength());

                    Log.d("BatteryStatus", "Received battery status: " + batteryStatus); // Log the response

                    // Update the UI with the battery status
                    getActivity().runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            TextView batteryText = view.findViewById(R.id.txt_battery);
                            batteryText.setText("Battery: " + batteryStatus + "%");
                        }
                    });

                } catch (IOException e) {
                    Log.e("BatteryStatus", "Error communicating with the drone: " + e.getMessage());
                    e.printStackTrace();
                } finally {
                    if (ds != null) {
                        ds.close();
                    }
                }
            }
        });
        thread.start();
    }


    private void sendMessage(final String message) {
        Thread thread = new Thread(new Runnable() {
            String stringData;

            @Override
            public void run() {
                DatagramSocket ds = null;
                try {
                    ds = new DatagramSocket();
                    // IP Address below is the IP address of that Device where server socket is opened.
                    InetAddress serverAddr = InetAddress.getByName("192.168.10.1");
                    DatagramPacket dp;
                    dp = new DatagramPacket(message.getBytes(), message.length(), serverAddr, 8889);
                    ds.send(dp);
                    byte[] lMsg = new byte[1000];
                    dp = new DatagramPacket(lMsg, lMsg.length);
                    ds.receive(dp);
                    stringData = new String(lMsg, 0, dp.getLength());
                } catch (IOException e) {
                    e.printStackTrace();
                } finally {
                    if (ds != null) {
                        ds.close();
                    }
                }
            }
        });
        thread.start();
    }
}