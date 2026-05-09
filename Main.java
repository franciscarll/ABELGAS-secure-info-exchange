import javax.crypto.Cipher;
import javax.crypto.spec.SecretKeySpec;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.math.BigInteger;
import java.util.*;
import java.util.List;

public class Main extends JFrame {

    // ── Colors ──────────────────────────────────────────────────────────────
    static final Color BG_MAIN    = new Color(0x1A1D2E);
    static final Color BG_PANEL   = new Color(0x252840);
    static final Color BG_CARD    = new Color(0x2F3350);
    static final Color BG_MONO    = new Color(0x1E2235);
    static final Color ACCENT_BLUE  = new Color(0x4F8EF7);
    static final Color ACCENT_TEAL  = new Color(0x6EE7B7);
    static final Color ACCENT_AMBER = new Color(0xF59E0B);
    static final Color ACCENT_RED   = new Color(0xF87171);
    static final Color ACCENT_GREEN = new Color(0x4ADE80);
    static final Color TEXT_PRIMARY = new Color(0xF0F4FF);
    static final Color TEXT_SEC     = new Color(0x9CA3C4);
    static final Color BORDER_CLR   = new Color(0x3D4166);

    // ── DH Parameters ───────────────────────────────────────────────────────
    static final BigInteger P = BigInteger.valueOf(199);
    static final BigInteger G = BigInteger.valueOf(127);

    // ── UI Fields ───────────────────────────────────────────────────────────
    private JTextField tfKeyA, tfKeyB, tfMessage;
    private JPanel tabKeyExchange, tabEncrypt, tabDecrypt;
    private JTabbedPane tabbedPane;

    public Main() {
        setTitle("Secure Information Exchange Simulator");
        setSize(1100, 750);
        setMinimumSize(new Dimension(900, 600));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        getContentPane().setBackground(BG_MAIN);
        setLayout(new BorderLayout(0, 0));

        add(buildHeader(), BorderLayout.NORTH);
        add(buildTabs(),   BorderLayout.CENTER);
        add(buildFooter(), BorderLayout.SOUTH);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  HEADER
    // ════════════════════════════════════════════════════════════════════════
    private JPanel buildHeader() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(BG_PANEL);
        outer.setBorder(new MatteBorder(0, 0, 1, 0, BORDER_CLR));

        // Title bar
        JPanel titleBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 10));
        titleBar.setBackground(BG_PANEL);
        JLabel icon = new JLabel("🔐");
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 22));
        JLabel title = styledLabel("Secure Information Exchange Program", TEXT_PRIMARY,
                new Font("Segoe UI", Font.BOLD, 16));
        JLabel sub = styledLabel("Diffie-Hellman  ·  AES-128  ·  p=199  ·  g=127", TEXT_SEC,
                new Font("Segoe UI", Font.PLAIN, 12));
        JPanel titleGroup = new JPanel();
        titleGroup.setLayout(new BoxLayout(titleGroup, BoxLayout.Y_AXIS));
        titleGroup.setBackground(BG_PANEL);
        titleGroup.add(title);
        titleGroup.add(Box.createVerticalStrut(2));
        titleGroup.add(sub);
        titleBar.add(icon);
        titleBar.add(titleGroup);
        outer.add(titleBar, BorderLayout.NORTH);

        // Input row
        JPanel inputRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 10));
        inputRow.setBackground(BG_PANEL);

        inputRow.add(styledLabel("Private Key A:", TEXT_SEC, new Font("Segoe UI", Font.PLAIN, 12)));
        tfKeyA = styledTextField(6);
        tfKeyA.setText("57");
        inputRow.add(tfKeyA);

        inputRow.add(styledLabel("Private Key B:", TEXT_SEC, new Font("Segoe UI", Font.PLAIN, 12)));
        tfKeyB = styledTextField(6);
        tfKeyB.setText("167");
        inputRow.add(tfKeyB);

        inputRow.add(styledLabel("Message (User A):", TEXT_SEC, new Font("Segoe UI", Font.PLAIN, 12)));
        tfMessage = styledTextField(38);
        tfMessage.setText("The Mandalorian Must Always Recite, This is The Way!");
        inputRow.add(tfMessage);

        JButton btnRun = buildButton("▶  Run Simulation", ACCENT_BLUE, TEXT_PRIMARY);
        btnRun.addActionListener(e -> runSimulation());
        inputRow.add(btnRun);

        JButton btnClear = buildButton("✕  Clear", BG_CARD, TEXT_SEC);
        btnClear.addActionListener(e -> clearAll());
        inputRow.add(btnClear);

        outer.add(inputRow, BorderLayout.CENTER);
        return outer;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  TABS
    // ════════════════════════════════════════════════════════════════════════
    private JTabbedPane buildTabs() {
        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(BG_MAIN);
        tabbedPane.setForeground(TEXT_PRIMARY);
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabbedPane.setBorder(BorderFactory.createEmptyBorder());

        tabKeyExchange = new JPanel();
        tabKeyExchange.setLayout(new BoxLayout(tabKeyExchange, BoxLayout.Y_AXIS));
        tabKeyExchange.setBackground(BG_MAIN);
        tabKeyExchange.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        tabEncrypt = new JPanel();
        tabEncrypt.setLayout(new BoxLayout(tabEncrypt, BoxLayout.Y_AXIS));
        tabEncrypt.setBackground(BG_MAIN);
        tabEncrypt.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        tabDecrypt = new JPanel();
        tabDecrypt.setLayout(new BoxLayout(tabDecrypt, BoxLayout.Y_AXIS));
        tabDecrypt.setBackground(BG_MAIN);
        tabDecrypt.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        tabbedPane.addTab("🔑  Key Exchange",      scrollWrap(tabKeyExchange));
        tabbedPane.addTab("🔒  Message & Encrypt",  scrollWrap(tabEncrypt));
        tabbedPane.addTab("🔓  Decrypt & Verify",   scrollWrap(tabDecrypt));

        // Style tab colors via UI defaults
        UIManager.put("TabbedPane.selected",    BG_PANEL);
        UIManager.put("TabbedPane.background",  BG_MAIN);
        UIManager.put("TabbedPane.foreground",  TEXT_PRIMARY);
        UIManager.put("TabbedPane.contentBorderInsets", new Insets(0, 0, 0, 0));

        return tabbedPane;
    }

    private JScrollPane scrollWrap(JPanel panel) {
        JScrollPane sp = new JScrollPane(panel,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBackground(BG_MAIN);
        sp.getViewport().setBackground(BG_MAIN);
        sp.setBorder(BorderFactory.createEmptyBorder());
        sp.getVerticalScrollBar().setUnitIncrement(16);
        return sp;
    }

    private JPanel buildFooter() {
        JPanel f = new JPanel(new FlowLayout(FlowLayout.RIGHT, 16, 6));
        f.setBackground(BG_PANEL);
        f.setBorder(new MatteBorder(1, 0, 0, 0, BORDER_CLR));
        f.add(styledLabel("p = 199   g = 127   AES-128/ECB/NoPadding   Padding: '@'",
                TEXT_SEC, new Font("Consolas", Font.PLAIN, 11)));
        return f;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  SIMULATION LOGIC
    // ════════════════════════════════════════════════════════════════════════
    private void runSimulation() {
        int keyA, keyB;
        try {
            keyA = Integer.parseInt(tfKeyA.getText().trim());
            keyB = Integer.parseInt(tfKeyB.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,
                    "Private keys must be integers.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }
        String message = tfMessage.getText();
        if (message.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter a message.", "Input Error",
                    JOptionPane.ERROR_MESSAGE);
            return;
        }

        clearAll();

        // DH computations
        BigInteger a = BigInteger.valueOf(keyA);
        BigInteger b = BigInteger.valueOf(keyB);
        BigInteger pubA = G.modPow(a, P);
        BigInteger pubB = G.modPow(b, P);
        BigInteger sharedByA = pubB.modPow(a, P);
        BigInteger sharedByB = pubA.modPow(b, P);
        int sharedKey = sharedByA.intValue();

        // AES Key
        String aesKeyStr = deriveAESKeyString(sharedKey);
        byte[] aesKeyBytes = aesKeyStr.getBytes(java.nio.charset.StandardCharsets.US_ASCII);

        // Chunks
        List<String> chunks = chunkMessage(message, 16);

        // Encrypt
        List<byte[]> encryptedChunks = new ArrayList<>();
        for (String chunk : chunks) {
            encryptedChunks.add(aesEncrypt(chunk.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1), aesKeyBytes));
        }

        // Full ciphertext
        byte[] fullCipher = concatBytes(encryptedChunks);

        // Decrypt
        List<byte[]> cipherBlocks = splitBytes(fullCipher, 16);
        List<String> decryptedChunks = new ArrayList<>();
        for (byte[] block : cipherBlocks) {
            byte[] dec = aesDecrypt(block, aesKeyBytes);
            decryptedChunks.add(new String(dec, java.nio.charset.StandardCharsets.ISO_8859_1));
        }
        String finalMessage = String.join("", decryptedChunks).replaceAll("@+$", "");

        // ── Build UI via SwingWorker ─────────────────────────────────────
        final int kA = keyA, kB = keyB;
        SwingWorker<Void, Runnable> worker = new SwingWorker<Void, Runnable>() {
            private void pause(long ms) {
                try { Thread.sleep(ms); } catch (InterruptedException ignored) {}
            }
            @Override protected Void doInBackground() throws Exception {
                // TAB 1 — Key Exchange
                publish(() -> tabKeyExchange.add(buildCard(ACCENT_BLUE, "Step 1 · Private Key A Analysis",
                        formatKeyAnalysis(kA))));
                pause(80);
                publish(() -> tabKeyExchange.add(buildCard(ACCENT_BLUE, "Step 2 · Private Key B Analysis",
                        formatKeyAnalysis(kB))));
                pause(80);
                publish(() -> tabKeyExchange.add(buildCard(ACCENT_BLUE,
                        "Step 3 · Public Values  (g^key mod p = 127^key mod 199)",
                        String.format("Public Value A  =  127^%d mod 199  =  %d%n" +
                                      "Public Value B  =  127^%d mod 199  =  %d",
                                kA, pubA, kB, pubB))));
                pause(80);
                publish(() -> tabKeyExchange.add(buildCard(ACCENT_TEAL,
                        "Step 4 · Shared Key Verification",
                        String.format("Computed by A:  %d^%d mod 199  =  %d%n" +
                                      "Computed by B:  %d^%d mod 199  =  %d%n%n" +
                                      "Match: %s",
                                pubB.intValue(), kA, sharedByA,
                                pubA.intValue(), kB, sharedByB,
                                sharedByA.equals(sharedByB) ? "YES — Shared key established!" : "NO — ERROR"))));
                pause(80);
                publish(() -> tabKeyExchange.add(buildCard(ACCENT_TEAL,
                        "Step 5 · AES-128 Key Derivation",
                        formatAESKeyDerivation(sharedKey, aesKeyStr, aesKeyBytes))));
                pause(80);
                publish(() -> { tabKeyExchange.revalidate(); tabKeyExchange.repaint(); });

                // TAB 2 — Encrypt
                pause(100);
                publish(() -> tabEncrypt.add(buildCard(ACCENT_AMBER,
                        "Step 6 · Message Chunking  (16 chars per block, padded with '@')",
                        formatChunks(chunks))));
                pause(80);
                publish(() -> tabEncrypt.add(buildEncryptTable(chunks, encryptedChunks)));
                pause(80);
                publish(() -> tabEncrypt.add(buildCard(ACCENT_RED,
                        "Step 8 · Full Ciphertext (Concatenated Encrypted Blocks)",
                        toHex(fullCipher))));
                pause(80);
                publish(() -> { tabEncrypt.revalidate(); tabEncrypt.repaint(); });

                // TAB 3 — Decrypt
                pause(100);
                publish(() -> tabDecrypt.add(buildCard(ACCENT_RED,
                        "Step 9 · Ciphertext Split into 16-byte Blocks",
                        formatCipherBlocks(cipherBlocks))));
                pause(80);
                publish(() -> tabDecrypt.add(buildDecryptTable(cipherBlocks, decryptedChunks)));
                pause(80);
                publish(() -> tabDecrypt.add(buildFinalMessageCard(finalMessage)));
                pause(80);
                publish(() -> { tabDecrypt.revalidate(); tabDecrypt.repaint(); });
                return null;
            }

            @Override protected void process(List<Runnable> chunks2) {
                chunks2.forEach(Runnable::run);
            }
        };
        worker.execute();
        tabbedPane.setSelectedIndex(0);
    }

    // ════════════════════════════════════════════════════════════════════════
    //  CRYPTO HELPERS
    // ════════════════════════════════════════════════════════════════════════
    static String deriveAESKeyString(int sharedKey) {
        String s = String.valueOf(sharedKey);
        StringBuilder sb = new StringBuilder();
        if (s.length() == 1) {
            for (int i = 0; i < 8; i++) sb.append(s).append("C");
        } else if (s.length() == 2) {
            for (int i = 0; i < 4; i++) sb.append(s).append("DD");
        } else {
            for (int i = 0; i < 4; i++) sb.append(s).append("F");
            // 3-char key: "XXXF" × 4 = 16 chars
        }
        return sb.toString();
    }

    static byte[] aesEncrypt(byte[] data, byte[] key) {
        try {
            SecretKeySpec ks = new SecretKeySpec(key, "AES");
            Cipher c = Cipher.getInstance("AES/ECB/NoPadding");
            c.init(Cipher.ENCRYPT_MODE, ks);
            return c.doFinal(data);
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    static byte[] aesDecrypt(byte[] data, byte[] key) {
        try {
            SecretKeySpec ks = new SecretKeySpec(key, "AES");
            Cipher c = Cipher.getInstance("AES/ECB/NoPadding");
            c.init(Cipher.DECRYPT_MODE, ks);
            return c.doFinal(data);
        } catch (Exception e) { throw new RuntimeException(e); }
    }

    static List<String> chunkMessage(String msg, int size) {
        List<String> chunks = new ArrayList<>();
        for (int i = 0; i < msg.length(); i += size) {
            String chunk = msg.substring(i, Math.min(i + size, msg.length()));
            while (chunk.length() < size) chunk += "@";
            chunks.add(chunk);
        }
        return chunks;
    }

    static byte[] concatBytes(List<byte[]> list) {
        int total = list.stream().mapToInt(b -> b.length).sum();
        byte[] out = new byte[total];
        int pos = 0;
        for (byte[] b : list) { System.arraycopy(b, 0, out, pos, b.length); pos += b.length; }
        return out;
    }

    static List<byte[]> splitBytes(byte[] data, int blockSize) {
        List<byte[]> blocks = new ArrayList<>();
        for (int i = 0; i < data.length; i += blockSize) {
            int end = Math.min(i + blockSize, data.length);
            blocks.add(Arrays.copyOfRange(data, i, end));
        }
        return blocks;
    }

    static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            if (i > 0) sb.append(" ");
            sb.append(String.format("%02X", bytes[i]));
        }
        return sb.toString();
    }

    static String toBinary(int val) {
        return String.format("%8s", Integer.toBinaryString(val)).replace(' ', '0');
    }

    // ════════════════════════════════════════════════════════════════════════
    //  FORMAT HELPERS
    // ════════════════════════════════════════════════════════════════════════
    static String formatKeyAnalysis(int key) {
        char c = (char) key;
        String display = (key >= 32 && key < 127) ? String.valueOf(c) : "(non-printable)";
        return String.format(
                "Decimal  :  %d%n" +
                "Binary   :  %s%n" +
                "Hex      :  %02X%n" +
                "ASCII    :  '%s'",
                key, toBinary(key), key, display);
    }

    static String formatAESKeyDerivation(int sharedKey, String keyStr, byte[] keyBytes) {
        String digits = String.valueOf(sharedKey);
        String pattern;
        if (digits.length() == 1)      pattern = "[" + digits + " + C]  ×  8";
        else if (digits.length() == 2)  pattern = "[" + digits + " + DD]  ×  4";
        else                            pattern = "[" + digits + " + F]  ×  4";
        return String.format(
                "Shared Key         :  %d%n" +
                "Decimal Digits     :  \"%s\"  (%d digit%s)%n" +
                "Pattern Applied    :  %s%n" +
                "AES Key String     :  \"%s\"%n" +
                "AES Key (hex)      :  %s%n" +
                "Key Length         :  %d bytes  (%d bits)",
                sharedKey, digits, digits.length(), digits.length() == 1 ? "" : "s",
                pattern, keyStr, toHex(keyBytes), keyBytes.length, keyBytes.length * 8);
    }

    static String formatChunks(List<String> chunks) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < chunks.size(); i++) {
            String ch = chunks.get(i);
            byte[] b = ch.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1);
            sb.append(String.format("Block %2d  |  %-18s|  %s%n",
                    i + 1, "\"" + ch + "\"", toHex(b)));
        }
        return sb.toString().trim();
    }

    static String formatCipherBlocks(List<byte[]> blocks) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < blocks.size(); i++) {
            sb.append(String.format("Block %2d  |  %s%n", i + 1, toHex(blocks.get(i))));
        }
        return sb.toString().trim();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  UI BUILDER HELPERS
    // ════════════════════════════════════════════════════════════════════════

    /** Card with colored left border */
    private JPanel buildCard(Color accent, String title, String content) {
        JPanel card = new JPanel(new BorderLayout(0, 8)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(accent);
                g.fillRect(0, 0, 4, getHeight());
            }
        };
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 1, BORDER_CLR),
                BorderFactory.createEmptyBorder(12, 16, 12, 12)));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));
        card.setAlignmentX(LEFT_ALIGNMENT);

        JLabel lbl = styledLabel(title, TEXT_PRIMARY, new Font("Segoe UI", Font.BOLD, 13));
        card.add(lbl, BorderLayout.NORTH);

        JTextArea ta = new JTextArea(content);
        ta.setFont(new Font("Consolas", Font.PLAIN, 12));
        ta.setForeground(ACCENT_TEAL);
        ta.setBackground(BG_MONO);
        ta.setEditable(false);
        ta.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        ta.setOpaque(true);

        JScrollPane sp = new JScrollPane(ta,
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_AS_NEEDED);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1));
        sp.getViewport().setBackground(BG_MONO);
        card.add(sp, BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_MAIN);
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        wrapper.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildEncryptTable(List<String> chunks, List<byte[]> encChunks) {
        String[] cols = {"#", "Sub-message (text)", "Plaintext Hex", "Encrypted Hex"};
        Object[][] data = new Object[chunks.size()][4];
        for (int i = 0; i < chunks.size(); i++) {
            data[i][0] = i + 1;
            data[i][1] = chunks.get(i);
            data[i][2] = toHex(chunks.get(i).getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
            data[i][3] = toHex(encChunks.get(i));
        }
        return buildTableCard(ACCENT_RED, "Step 7 · Encryption Table  (each 16-byte block)", cols, data,
                new int[]{30, 160, 320, 320});
    }

    private JPanel buildDecryptTable(List<byte[]> cipherBlocks, List<String> decChunks) {
        String[] cols = {"#", "Ciphertext Hex", "Decrypted Text", "Decrypted Hex"};
        Object[][] data = new Object[cipherBlocks.size()][4];
        for (int i = 0; i < cipherBlocks.size(); i++) {
            String dec = decChunks.get(i);
            data[i][0] = i + 1;
            data[i][1] = toHex(cipherBlocks.get(i));
            data[i][2] = dec;
            data[i][3] = toHex(dec.getBytes(java.nio.charset.StandardCharsets.ISO_8859_1));
        }
        return buildTableCard(ACCENT_GREEN, "Step 10 · Decryption Table  (each 16-byte block)", cols, data,
                new int[]{30, 320, 160, 320});
    }

    private JPanel buildTableCard(Color accent, String title, String[] cols, Object[][] data, int[] widths) {
        JPanel card = new JPanel(new BorderLayout(0, 8)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(accent);
                g.fillRect(0, 0, 4, getHeight());
            }
        };
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 1, BORDER_CLR),
                BorderFactory.createEmptyBorder(12, 16, 12, 12)));
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        card.add(styledLabel(title, TEXT_PRIMARY, new Font("Segoe UI", Font.BOLD, 13)), BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.setBackground(BG_MONO);
        table.setForeground(TEXT_PRIMARY);
        table.setGridColor(BORDER_CLR);
        table.setFont(new Font("Consolas", Font.PLAIN, 11));
        table.setRowHeight(24);
        table.setSelectionBackground(new Color(0x4F8EF7, false));
        table.setSelectionForeground(TEXT_PRIMARY);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);

        JTableHeader header = table.getTableHeader();
        header.setBackground(BG_PANEL);
        header.setForeground(accent);
        header.setFont(new Font("Segoe UI", Font.BOLD, 11));
        header.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_CLR));

        // Alt row colors
        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean foc, int row, int col) {
                super.getTableCellRendererComponent(t, val, sel, foc, row, col);
                setBackground(row % 2 == 0 ? BG_MONO : BG_CARD);
                setForeground(col == 0 ? TEXT_SEC : ACCENT_TEAL);
                setFont(new Font("Consolas", Font.PLAIN, 11));
                setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return this;
            }
        });

        // Column widths
        TableColumnModel cm = table.getColumnModel();
        for (int i = 0; i < widths.length && i < cm.getColumnCount(); i++) {
            cm.getColumn(i).setPreferredWidth(widths[i]);
        }

        JScrollPane sp = new JScrollPane(table);
        sp.setBorder(BorderFactory.createLineBorder(BORDER_CLR, 1));
        sp.getViewport().setBackground(BG_MONO);
        sp.setPreferredSize(new Dimension(0, 24 * data.length + 30));
        card.add(sp, BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_MAIN);
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        wrapper.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private JPanel buildFinalMessageCard(String msg) {
        JPanel card = new JPanel(new BorderLayout(0, 8)) {
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                g.setColor(ACCENT_GREEN);
                g.fillRect(0, 0, 4, getHeight());
            }
        };
        card.setBackground(BG_CARD);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 1, 1, BORDER_CLR),
                BorderFactory.createEmptyBorder(16, 16, 16, 12)));
        card.setAlignmentX(LEFT_ALIGNMENT);
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JLabel lbl = styledLabel("✔  Final Decrypted Message", ACCENT_GREEN,
                new Font("Segoe UI", Font.BOLD, 14));
        card.add(lbl, BorderLayout.NORTH);

        JTextArea ta = new JTextArea(msg);
        ta.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        ta.setForeground(TEXT_PRIMARY);
        ta.setBackground(BG_MONO);
        ta.setEditable(false);
        ta.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        card.add(ta, BorderLayout.CENTER);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(BG_MAIN);
        wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        wrapper.setAlignmentX(LEFT_ALIGNMENT);
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private void clearAll() {
        tabKeyExchange.removeAll();
        tabEncrypt.removeAll();
        tabDecrypt.removeAll();
        tabKeyExchange.revalidate(); tabKeyExchange.repaint();
        tabEncrypt.revalidate();     tabEncrypt.repaint();
        tabDecrypt.revalidate();     tabDecrypt.repaint();
    }

    // ════════════════════════════════════════════════════════════════════════
    //  WIDGET FACTORIES
    // ════════════════════════════════════════════════════════════════════════
    static JLabel styledLabel(String text, Color fg, Font font) {
        JLabel l = new JLabel(text);
        l.setForeground(fg);
        l.setFont(font);
        return l;
    }

    static JTextField styledTextField(int cols) {
        JTextField tf = new JTextField(cols);
        tf.setBackground(BG_MONO);
        tf.setForeground(TEXT_PRIMARY);
        tf.setCaretColor(TEXT_PRIMARY);
        tf.setFont(new Font("Consolas", Font.PLAIN, 13));
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_CLR),
                BorderFactory.createEmptyBorder(4, 8, 4, 8)));
        return tf;
    }

    static JButton buildButton(String text, Color bg, Color fg) {
        JButton b = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bg.darker() :
                            getModel().isRollover() ? bg.brighter() : bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setForeground(fg);
        b.setFont(new Font("Segoe UI", Font.BOLD, 12));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createEmptyBorder(8, 18, 8, 18));
        return b;
    }

    // ════════════════════════════════════════════════════════════════════════
    //  MAIN
    // ════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); }
        catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> new Main().setVisible(true));
    }
}