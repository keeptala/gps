package com.assignment3;

import nz.sodium.StreamSink;
import javax.swing.*;
import java.awt.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

public class GpsGUI extends JFrame {

    private static final int NUM_TRACKERS = 10;
    private final Map<Integer, JLabel> trackerLabels = new ConcurrentHashMap<>();
    private final JLabel combinedLabel = new JLabel("<html></html>");
    private final JTextField latField = new JTextField("0.0", 8);
    private final JTextField lonField = new JTextField("0.0", 8);
    private final JTextArea distanceArea = new JTextArea(5, 20);
    private final DecimalFormat df = new DecimalFormat("0.0000");

    private double rangeLat = 0.0;
    private double rangeLon = 0.0;
    private final Map<Integer, java.util.Timer> clearTimers = new ConcurrentHashMap<>();

    public GpsGUI() {
        super("GPS Tracking System");
        setLayout(new BorderLayout());

        JPanel trackerPanel = new JPanel(new GridLayout(NUM_TRACKERS, 1));
        for (int i = 1; i <= NUM_TRACKERS; i++) {
            JLabel lbl = new JLabel("Tracker " + i + ": waiting for data...");
            trackerPanel.add(lbl);
            trackerLabels.put(i, lbl);
        }

        JPanel controlPanel = new JPanel();
        JButton setRangeBtn = new JButton("Set Range");
        setRangeBtn.addActionListener(e -> {
            try {
                rangeLat = Double.parseDouble(latField.getText());
                rangeLon = Double.parseDouble(lonField.getText());
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Invalid latitude/longitude input");
            }
        });
        controlPanel.add(new JLabel("Latitude:"));
        controlPanel.add(latField);
        controlPanel.add(new JLabel("Longitude:"));
        controlPanel.add(lonField);
        controlPanel.add(setRangeBtn);

        JPanel combinedPanel = new JPanel(new BorderLayout());
        combinedPanel.setBorder(BorderFactory.createTitledBorder("Combined Display (within range)"));
        combinedPanel.add(new JScrollPane(combinedLabel), BorderLayout.CENTER);

        JPanel distancePanel = new JPanel(new BorderLayout());
        distancePanel.setBorder(BorderFactory.createTitledBorder("Distance (last 5 min)"));
        distanceArea.setEditable(false);
        distancePanel.add(new JScrollPane(distanceArea), BorderLayout.CENTER);

        JPanel rightPanel = new JPanel(new GridLayout(2, 1));
        rightPanel.add(combinedPanel);
        rightPanel.add(distancePanel);

        add(trackerPanel, BorderLayout.WEST);
        add(controlPanel, BorderLayout.NORTH);
        add(rightPanel, BorderLayout.CENTER);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 500);
        setVisible(true);

        startEventSimulation();
    }

    private void startEventSimulation() {
        StreamSink<GpsEvent> eventStream = new StreamSink<>();

        java.util.Timer eventTimer = new java.util.Timer();
        eventTimer.scheduleAtFixedRate(new java.util.TimerTask() {
            private final Random rng = new Random();

            @Override
            public void run() {
                int trackerId = rng.nextInt(NUM_TRACKERS) + 1;
                double lat = -35 + rng.nextDouble();
                double lon = 138 + rng.nextDouble();
                double distance = rng.nextDouble() * 1000;
                GpsEvent evt = new GpsEvent(trackerId, lat, lon, distance);
                SwingUtilities.invokeLater(() -> updateGUI(evt));
                eventStream.send(evt);
            }
        }, 0, 1000);
    }

    private void updateGUI(GpsEvent evt) {
        JLabel lbl = trackerLabels.get(evt.getTrackerId());
        lbl.setText("Tracker " + evt.getTrackerId() + ": (" +
                df.format(evt.getLatitude()) + ", " +
                df.format(evt.getLongitude()) + ")  Distance: " +
                df.format(evt.getDistance()) + "m");

        // cancel previous clear timer if exists
        if (clearTimers.containsKey(evt.getTrackerId())) {
            clearTimers.get(evt.getTrackerId()).cancel();
        }

        // schedule a clear after 3 seconds
        java.util.Timer t = new java.util.Timer();
        clearTimers.put(evt.getTrackerId(), t);
        t.schedule(new java.util.TimerTask() {
            @Override
            public void run() {
                SwingUtilities.invokeLater(() ->
                        lbl.setText("Tracker " + evt.getTrackerId() + ": waiting for data..."));
            }
        }, 3000);

        // update combined panel if in range
        if (Math.abs(evt.getLatitude() - rangeLat) < 0.01 &&
                Math.abs(evt.getLongitude() - rangeLon) < 0.01) {
            combinedLabel.setText("<html>" + combinedLabel.getText() +
                    "Tracker " + evt.getTrackerId() + ": (" +
                    df.format(evt.getLatitude()) + ", " +
                    df.format(evt.getLongitude()) + ")<br></html>");
        }

        distanceArea.append("Tracker " + evt.getTrackerId() + ": " +
                df.format(evt.getDistance()) + " m (last 5 min)\n");
        if (distanceArea.getText().split("\n").length > 10)
            distanceArea.setText(distanceArea.getText().replaceFirst(".*\n", ""));
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(GpsGUI::new);
    }
}
