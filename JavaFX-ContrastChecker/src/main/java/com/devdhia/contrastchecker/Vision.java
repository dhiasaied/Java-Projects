package com.devdhia.contrastchecker;

/**
 * Approximate simulation of colour vision deficiencies. The matrices are the full-severity
 * values published by Machado, Oliveira and Fernandes (2009), applied in linear RGB.
 */
public enum Vision {

    TYPICAL("Typical vision", new double[][]{{1, 0, 0}, {0, 1, 0}, {0, 0, 1}}),
    PROTANOPIA("Protanopia (red)", new double[][]{
            {0.152286, 1.052583, -0.204868}, {0.114503, 0.786281, 0.099216}, {-0.003882, -0.048116, 1.051998}}),
    DEUTERANOPIA("Deuteranopia (green)", new double[][]{
            {0.367322, 0.860646, -0.227968}, {0.280085, 0.672501, 0.047413}, {-0.011820, 0.042940, 0.968881}}),
    TRITANOPIA("Tritanopia (blue)", new double[][]{
            {1.255528, -0.076749, -0.178779}, {-0.078411, 0.930809, 0.147602}, {0.004733, 0.691367, 0.303900}});

    private final String label;
    private final double[][] matrix;

    Vision(String label, double[][] matrix) {
        this.label = label;
        this.matrix = matrix;
    }

    public Rgb apply(Rgb color) {
        if (this == TYPICAL) {
            return color;
        }
        double[] in = {Contrast.linear(color.red()), Contrast.linear(color.green()), Contrast.linear(color.blue())};
        int[] out = new int[3];
        for (int row = 0; row < 3; row++) {
            double sum = matrix[row][0] * in[0] + matrix[row][1] * in[1] + matrix[row][2] * in[2];
            double c = Math.max(0, Math.min(1, sum));
            out[row] = (int) Math.round(255 * (c <= 0.0031308 ? c * 12.92 : 1.055 * Math.pow(c, 1 / 2.4) - 0.055));
        }
        return new Rgb(out[0], out[1], out[2]);
    }

    @Override
    public String toString() {
        return label;
    }
}
