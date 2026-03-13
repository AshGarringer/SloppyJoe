/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package game;

import engine.files.FileLoader;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import javax.swing.SpinnerNumberModel;

/**
 *
 * @author cookiebot
 */
public final class HitboxEditor extends javax.swing.JFrame {

    public static int frameSelected = 0;
    Rectangle[][] hitboxes;
    Rectangle[][] hurtboxes;
    public static ArrayList<Rectangle> workingFrame;
    public static ArrayList<Integer> workingFrameType;
    public static int hitboxSelected = 0;
    ArrayList<Rectangle> copied;
    ArrayList<Integer> copiedType;

    /**
     * Creates new form HitboxEditor
     */
    public HitboxEditor() {
        Images.load();
        initComponents();
        loadHitboxes();
        setWorkingFrame();
        setHitboxSpinners();
        copied = new ArrayList<>();
        frameSpinner.setModel(new SpinnerNumberModel(0, 0, Images.cuts.size() - 1, 1));
        typeSpinner.setModel(new SpinnerNumberModel(0, 0, 1, 1));
        jPanel3.repaint();
    }

    public void saveWorkingFrame() {
        int hitcount = 0;
        int hurtcount = 0;

        for (int i = 0; i < workingFrame.size(); i++) {
            if (workingFrameType.get(i) == 0) {
                hurtcount++;
            } else {
                hitcount++;
            }
        }
        Rectangle[] hit = new Rectangle[hitcount];
        Rectangle[] hurt = new Rectangle[hurtcount];
        int hitcounter = 0;
        int hurtcounter = 0;
        for (int i = 0; i < workingFrame.size(); i++) {
            if (workingFrameType.get(i) == 0) {
                hurt[hurtcounter] = workingFrame.get(i);
                hurtcounter++;
            } else {
                hit[hitcounter] = workingFrame.get(i);
                hitcounter++;
            }
        }
        hitboxes[frameSelected] = hit;
        hurtboxes[frameSelected] = hurt;
    }

    public void setWorkingFrame() {
        Rectangle[] hit = hitboxes[frameSelected];
        Rectangle[] hurt = hurtboxes[frameSelected];
        workingFrame = new ArrayList<>();
        workingFrameType = new ArrayList<>();
        for (int i = 0; i < hit.length; i++) {
            workingFrame.add(hit[i]);
            workingFrameType.add(1);
        }
        for (int i = 0; i < hurt.length; i++) {
            workingFrame.add(hurt[i]);
            workingFrameType.add(0);
        }

        hitboxSelected = 0;
        setHitboxModel();
        setHitboxSpinners();
    }

    public void setHitboxModel() {
        hitboxSpinner.setModel(new SpinnerNumberModel(0, 0, Math.max(workingFrame.size() - 1, 0), 1));
    }

    public void setHitboxSpinners() {
        if (hitboxSelected < workingFrame.size() && hitboxSelected >= 0) {
            Rectangle r = workingFrame.get(hitboxSelected);
            xSpinner.setModel(new SpinnerNumberModel(r.x, Math.min(r.x, 0), Math.max(r.x, 400), 1));
            ySpinner.setModel(new SpinnerNumberModel(r.y, Math.min(r.y, 0), Math.max(r.y, 400), 1));
            wSpinner.setModel(new SpinnerNumberModel(r.width, 0, Math.max(r.width, 400), 1));
            hSpinner.setModel(new SpinnerNumberModel(r.height, 0, Math.max(r.height, 400), 1));
            typeSpinner.setModel(new SpinnerNumberModel((int) (workingFrameType.get(hitboxSelected)), 0, 1, 1));
        }
    }

    public void loadHitboxes() {
        ArrayList<String> input = FileLoader.readLocalFile("/animations/hitboxes.txt");

        hurtboxes = new Rectangle[Images.all.size()][];
        hitboxes = new Rectangle[Images.all.size()][];

        for (int i = 0; i < input.size(); i++) {
            if (input.get(i).split("/").length > 0) {
                String[] frameHurtboxes = input.get(i).split("/")[0].split(",");

                hurtboxes[i] = new Rectangle[frameHurtboxes.length];
                for (int j = 0; j < frameHurtboxes.length; j++) {
                    String[] rect = frameHurtboxes[j].split("-");
                    if (rect[0].equals("")) {
                        continue;
                    }
                    hurtboxes[i][j] = new Rectangle(Integer.parseInt(rect[0]), Integer.parseInt(rect[1]),
                            Integer.parseInt(rect[2]), Integer.parseInt(rect[3]));
                }
            } else {
                hurtboxes[i] = new Rectangle[0];
                hitboxes[i] = new Rectangle[0];
                continue;
            }
            if (input.get(i).split("/").length > 1) {
                String[] frameHitboxes = input.get(i).split("/")[1].split(",");
                hitboxes[i] = new Rectangle[frameHitboxes.length];
                for (int j = 0; j < frameHitboxes.length; j++) {
                    String[] rect = frameHitboxes[j].split("-");
                    hitboxes[i][j] = new Rectangle(Integer.parseInt(rect[0]), Integer.parseInt(rect[1]),
                            Integer.parseInt(rect[2]), Integer.parseInt(rect[3]));
                }
            } else {
                hitboxes[i] = new Rectangle[0];
            }
        }
        for (int i = input.size(); i < Images.all.size(); i++) {
            hurtboxes[i] = new Rectangle[0];
            hitboxes[i] = new Rectangle[0];
        }
    }

    public void writeHitboxes() {
        saveWorkingFrame();
        String output = "";
        for (int i = 0; i < hitboxes.length; i++) {

            if (hurtboxes[i].length > 0) {
                for (int j = 0; j < hurtboxes[i].length; j++) {
                    Rectangle r = hurtboxes[i][j];
                    output = output + r.x + "-" + r.y + "-" + r.width + "-" + r.height + ",";
                }
                output = output.substring(0, output.length() - 1);
            }
            output = output + "/";
            if (hitboxes[i].length > 0) {
                for (int j = 0; j < hitboxes[i].length; j++) {
                    Rectangle r = hitboxes[i][j];
                    output = output + r.x + "-" + r.y + "-" + r.width + "-" + r.height + ",";
                }
                output = output.substring(0, output.length() - 1);
            }
            output = output + '\n';
        }
        output = output.substring(0, output.length() - 1);

        FileLoader.reWriteLocalFile(output, "resources/animations/hitboxes.txt");
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel3 = new CustomPanel();
        frameSpinner = new javax.swing.JSpinner();
        addHitbox = new javax.swing.JButton();
        removeHitbox = new javax.swing.JButton();
        hitboxSpinner = new javax.swing.JSpinner();
        xSpinner = new javax.swing.JSpinner();
        ySpinner = new javax.swing.JSpinner();
        wSpinner = new javax.swing.JSpinner();
        hSpinner = new javax.swing.JSpinner();
        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        copyFrame = new javax.swing.JButton();
        pasteFrame = new javax.swing.JButton();
        typeSpinner = new javax.swing.JSpinner();
        jLabel5 = new javax.swing.JLabel();
        saveButton = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setPreferredSize(new java.awt.Dimension(400, 400));
        jPanel3.addMouseMotionListener(new java.awt.event.MouseMotionAdapter() {
            public void mouseDragged(java.awt.event.MouseEvent evt) {
                jPanel3MouseDragged(evt);
            }
        });
        jPanel3.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                jPanel3MouseClicked(evt);
            }
        });
        jPanel3.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyPressed(java.awt.event.KeyEvent evt) {
                jPanel3KeyPressed(evt);
            }
        });

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 400, Short.MAX_VALUE)
        );

        frameSpinner.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                frameSpinnerStateChanged(evt);
            }
        });

        addHitbox.setText("Add Hitbox");
        addHitbox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                addHitboxActionPerformed(evt);
            }
        });

        removeHitbox.setText("Remove Hitbox");
        removeHitbox.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                removeHitboxActionPerformed(evt);
            }
        });

        hitboxSpinner.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                hitboxSpinnerStateChanged(evt);
            }
        });

        xSpinner.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                xSpinnerStateChanged(evt);
            }
        });

        ySpinner.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                ySpinnerStateChanged(evt);
            }
        });

        wSpinner.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                wSpinnerStateChanged(evt);
            }
        });

        hSpinner.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                hSpinnerStateChanged(evt);
            }
        });

        jLabel1.setText("X");

        jLabel2.setText("Y");

        jLabel3.setText("W");

        jLabel4.setText("H");

        copyFrame.setText("Copy Hitboxes");
        copyFrame.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                copyFrameActionPerformed(evt);
            }
        });

        pasteFrame.setText("Paste Hitboxes");
        pasteFrame.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                pasteFrameActionPerformed(evt);
            }
        });

        typeSpinner.addChangeListener(new javax.swing.event.ChangeListener() {
            public void stateChanged(javax.swing.event.ChangeEvent evt) {
                typeSpinnerStateChanged(evt);
            }
        });

        jLabel5.setText("Type");

        saveButton.setText("Save");
        saveButton.addActionListener(new java.awt.event.ActionListener() {
            public void actionPerformed(java.awt.event.ActionEvent evt) {
                saveButtonActionPerformed(evt);
            }
        });

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(37, 37, 37)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                    .addComponent(removeHitbox, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(addHitbox, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(frameSpinner, javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(hitboxSpinner, javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(jLabel2)
                            .addComponent(jLabel3)
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(wSpinner, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 89, Short.MAX_VALUE)
                            .addComponent(ySpinner, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(xSpinner, javax.swing.GroupLayout.Alignment.TRAILING)))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(typeSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(hSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, 89, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addComponent(copyFrame, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pasteFrame, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(saveButton, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap(39, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(51, 51, 51)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(frameSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(addHitbox)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(removeHitbox)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(hitboxSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(xSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel1))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(ySpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(wSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(hSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(typeSpinner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(copyFrame)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pasteFrame)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(saveButton))
                    .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(66, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void jPanel3KeyPressed(java.awt.event.KeyEvent evt) {//GEN-FIRST:event_jPanel3KeyPressed

    }//GEN-LAST:event_jPanel3KeyPressed

    private void frameSpinnerStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_frameSpinnerStateChanged
        writeHitboxes();
        frameSelected = ((Integer) frameSpinner.getValue());
        setWorkingFrame();
        jPanel3.repaint();
    }//GEN-LAST:event_frameSpinnerStateChanged

    private void addHitboxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_addHitboxActionPerformed
        workingFrame.add(new Rectangle(150, 150, 100, 100));
        workingFrameType.add(0);
        hitboxSelected = workingFrameType.size() - 1;
        setHitboxModel();
        setHitboxSpinners();
        jPanel3.repaint();
    }//GEN-LAST:event_addHitboxActionPerformed

    private void removeHitboxActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_removeHitboxActionPerformed
        if (!workingFrame.isEmpty() && hitboxSelected < workingFrame.size() && hitboxSelected >= 0) {
            workingFrame.remove(hitboxSelected);
            if (hitboxSelected > 0) {
                hitboxSelected--;
            }
        }
        setHitboxModel();
        setHitboxSpinners();
        jPanel3.repaint();
    }//GEN-LAST:event_removeHitboxActionPerformed

    private void hitboxSpinnerStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_hitboxSpinnerStateChanged
        hitboxSelected = (Integer) hitboxSpinner.getValue();
        setHitboxSpinners();
        jPanel3.repaint();
    }//GEN-LAST:event_hitboxSpinnerStateChanged

    private void xSpinnerStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_xSpinnerStateChanged
        if (workingFrame.size() <= hitboxSelected) {
            return;
        }
        Rectangle r = workingFrame.get(hitboxSelected);
        r.x = (Integer) xSpinner.getValue();
        workingFrame.set(hitboxSelected, r);
        jPanel3.repaint();
    }//GEN-LAST:event_xSpinnerStateChanged

    private void ySpinnerStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_ySpinnerStateChanged
        if (workingFrame.size() <= hitboxSelected) {
            return;
        }
        Rectangle r = workingFrame.get(hitboxSelected);
        r.y = (Integer) ySpinner.getValue();
        workingFrame.set(hitboxSelected, r);
        jPanel3.repaint();
    }//GEN-LAST:event_ySpinnerStateChanged

    private void wSpinnerStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_wSpinnerStateChanged
        if (workingFrame.size() <= hitboxSelected) {
            return;
        }
        Rectangle r = workingFrame.get(hitboxSelected);
        r.width = (Integer) wSpinner.getValue();
        workingFrame.set(hitboxSelected, r);
        jPanel3.repaint();
    }//GEN-LAST:event_wSpinnerStateChanged

    private void hSpinnerStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_hSpinnerStateChanged
        if (workingFrame.size() <= hitboxSelected) {
            return;
        }
        Rectangle r = workingFrame.get(hitboxSelected);
        r.height = (Integer) hSpinner.getValue();
        workingFrame.set(hitboxSelected, r);
        jPanel3.repaint();
    }//GEN-LAST:event_hSpinnerStateChanged

    private void copyFrameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_copyFrameActionPerformed
        copied = new ArrayList<>();
        copied.addAll(workingFrame);
        copiedType = new ArrayList<>();
        copiedType.addAll(workingFrameType);
        jPanel3.repaint();
    }//GEN-LAST:event_copyFrameActionPerformed

    private void pasteFrameActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_pasteFrameActionPerformed
        for (int i = 0; i < copied.size(); i++) {
            Rectangle r = copied.get(i);
            workingFrame.add(new Rectangle(r.x, r.y, r.width, r.height));
        }
        for (int i = 0; i < copiedType.size(); i++) {
            workingFrameType.add(copiedType.get(i) + 0);
        }
        setHitboxModel();
        jPanel3.repaint();
    }//GEN-LAST:event_pasteFrameActionPerformed

    private void typeSpinnerStateChanged(javax.swing.event.ChangeEvent evt) {//GEN-FIRST:event_typeSpinnerStateChanged
        if (workingFrame.size() <= hitboxSelected) {
            return;
        }
        if (workingFrameType.size() > hitboxSelected) {
            workingFrameType.set(hitboxSelected, (Integer) typeSpinner.getValue());
        }
        jPanel3.repaint();
    }//GEN-LAST:event_typeSpinnerStateChanged

    private void jPanel3MouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel3MouseClicked
        mouseClick(evt.getX(), evt.getY());
    }//GEN-LAST:event_jPanel3MouseClicked

    private void saveButtonActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_saveButtonActionPerformed
        writeHitboxes();
    }//GEN-LAST:event_saveButtonActionPerformed

    private void jPanel3MouseDragged(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_jPanel3MouseDragged
        mouseClick(evt.getX(), evt.getY());
    }//GEN-LAST:event_jPanel3MouseDragged

    public void mouseClick(int x, int y) {
        if (workingFrame.size() <= hitboxSelected) {
            workingFrame.add(new Rectangle(x - 50, y - 50, 100, 100));
            workingFrameType.add(0);
            hitboxSelected = workingFrameType.size() - 1;
            setHitboxModel();
            setHitboxSpinners();
            jPanel3.repaint();
            return;
        }
        Rectangle r = workingFrame.get(hitboxSelected);

        if (r.x + r.width / 4 < x && x < r.x + 3 * r.width / 4
                && r.y + r.height / 4 < y && y < r.y + 3 * r.height / 4) {
            r.x = x - r.width / 2;
            r.y = y - r.height / 2;
        } else {
            if (x <= r.x + r.width / 2) {
                r.width = r.width + r.x - x;
                r.x = x;
            } else {
                r.width = x - r.x;
            }

            if (y <= r.y + r.height / 2) {
                r.height = r.height + r.y - y;
                r.y = y;
            } else {
                r.height = y - r.y;
            }
        }

        workingFrame.set(hitboxSelected, r);

        setHitboxSpinners();
        jPanel3.repaint();
    }

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException ex) {
            java.util.logging.Logger.getLogger(HitboxEditor.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (InstantiationException ex) {
            java.util.logging.Logger.getLogger(HitboxEditor.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (IllegalAccessException ex) {
            java.util.logging.Logger.getLogger(HitboxEditor.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        } catch (javax.swing.UnsupportedLookAndFeelException ex) {
            java.util.logging.Logger.getLogger(HitboxEditor.class.getName()).log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(new Runnable() {
            public void run() {
                new HitboxEditor().setVisible(true);
            }
        });
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton addHitbox;
    private javax.swing.JButton copyFrame;
    private javax.swing.JSpinner frameSpinner;
    private javax.swing.JSpinner hSpinner;
    private javax.swing.JSpinner hitboxSpinner;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JButton pasteFrame;
    private javax.swing.JButton removeHitbox;
    private javax.swing.JButton saveButton;
    private javax.swing.JSpinner typeSpinner;
    private javax.swing.JSpinner wSpinner;
    private javax.swing.JSpinner xSpinner;
    private javax.swing.JSpinner ySpinner;
    // End of variables declaration//GEN-END:variables
}
// Custom JPanel class for drawing

class CustomPanel extends javax.swing.JPanel {

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // Call the superclass method to ensure proper rendering
        Graphics2D g2d = (Graphics2D) g;
        int selected = HitboxEditor.frameSelected;
        g2d.drawImage(Images.all.get(selected * 2), Images.cuts.get(selected).x, Images.cuts.get(selected).y, null);
        for (int i = 0; i < HitboxEditor.workingFrame.size(); i++) {
            Rectangle r = HitboxEditor.workingFrame.get(i);
            if (HitboxEditor.workingFrameType.get(i) == 1) {
                g2d.setColor(new Color(255, 255, 0, 100));
            } else {
                g2d.setColor(new Color(0, 100, 255, 100));
            }
            g2d.fillRect(r.x, r.y, r.width, r.height);
            if(HitboxEditor.hitboxSelected == i){
                g2d.setStroke(new BasicStroke(4));
                g2d.drawRect(r.x+2, r.y+2, r.width-4, r.height-4);
            }
        }
        
    }
}
