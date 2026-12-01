import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  FlatList,
  ScrollView,
  TextInput,
  TouchableOpacity,
  Alert,
  ActivityIndicator,
  Modal,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { CameraView, useCameraPermissions } from 'expo-camera';
import { Colors } from '../../constants/theme';
import api from '../../services/api';

export default function CreateInvoiceScreen({ navigation }) {
  const [customers, setCustomers] = useState([]);
  const [products, setProducts] = useState([]);
  const [selectedCustomer, setSelectedCustomer] = useState(null);
  const [selectedItems, setSelectedItems] = useState([]);
  const [paymentMode, setPaymentMode] = useState('Cash');
  const [paidAmount, setPaidAmount] = useState('');
  const [notes, setNotes] = useState('');
  const [loading, setLoading] = useState(false);
  const [submitting, setSubmitting] = useState(false);

  // Item Picker Modal State
  const [isPickerVisible, setIsPickerVisible] = useState(false);
  const [isScanning, setIsScanning] = useState(false);

  const [permission, requestPermission] = useCameraPermissions();

  useEffect(() => {
    loadData();
  }, []);

  const loadData = async () => {
    setLoading(true);
    try {
      const [custRes, prodRes] = await Promise.all([
        api.get('/api/v1/customers').catch(() => ({ data: { data: [] } })),
        api.get('/api/v1/products').catch(() => ({ data: { data: [] } })),
      ]);
      if (custRes.data?.data) {
        setCustomers(custRes.data.data);
        if (custRes.data.data.length > 0) {
          setSelectedCustomer(custRes.data.data[0]);
        }
      }
      if (prodRes.data?.data) {
        setProducts(prodRes.data.data);
      }
    } catch (e) {
      console.log('Error loading invoice form data:', e);
    } finally {
      setLoading(false);
    }
  };

  const addItemToInvoice = (product) => {
    const existing = selectedItems.find((i) => i.productId === product.id);
    if (existing) {
      setSelectedItems(
        selectedItems.map((i) =>
          i.productId === product.id ? { ...i, quantity: i.quantity + 1 } : i
        )
      );
    } else {
      setSelectedItems([
        ...selectedItems,
        {
          productId: product.id,
          name: product.name,
          unitPrice: product.sellingPrice,
          quantity: 1,
          gstRate: product.gstRate || 0,
        },
      ]);
    }
    setIsPickerVisible(false);
  };

  const updateItemQty = (productId, delta) => {
    setSelectedItems(
      selectedItems
        .map((i) => {
          if (i.productId === productId) {
            const newQty = i.quantity + delta;
            return newQty > 0 ? { ...i, quantity: newQty } : null;
          }
          return i;
        })
        .filter(Boolean)
    );
  };

  const calculateSubtotal = () =>
    selectedItems.reduce((acc, i) => acc + i.unitPrice * i.quantity, 0);

  const calculateTax = () =>
    selectedItems.reduce(
      (acc, i) => acc + (i.unitPrice * i.quantity * (i.gstRate || 0)) / 100,
      0
    );

  const calculateGrandTotal = () => calculateSubtotal() + calculateTax();

  const handleSaveInvoice = async () => {
    if (!selectedCustomer) {
      Alert.alert('Required', 'Please select a Customer for billing');
      return;
    }
    if (selectedItems.length === 0) {
      Alert.alert('Required', 'Please add at least one item to bill');
      return;
    }

    setSubmitting(true);
    try {
      const grandTotal = calculateGrandTotal();
      const paid = paidAmount ? parseFloat(paidAmount) : grandTotal;

      const payload = {
        customerId: selectedCustomer.id,
        paymentMode,
        paidAmount: paid,
        notes: notes || 'Generated from Mobile App',
        items: selectedItems.map((i) => ({
          productId: i.productId,
          quantity: i.quantity,
          unitPrice: i.unitPrice,
        })),
      };

      const res = await api.post('/api/v1/invoices', payload);
      if (res.data?.data || res.data?.success) {
        Alert.alert('Success', 'Sales Invoice created & stock deducted successfully!', [
          { text: 'OK', onPress: () => navigation.goBack() },
        ]);
      } else {
        Alert.alert('Error', res.data?.message || 'Invoice creation failed');
      }
    } catch (e) {
      Alert.alert('Error', e.response?.data?.message || e.message);
    } finally {
      setSubmitting(false);
    }
  };

  const startBarcodeScanner = async () => {
    if (!permission?.granted) {
      const res = await requestPermission();
      if (!res.granted) {
        Alert.alert('Permission Denied', 'Camera permission is required to scan barcodes');
        return;
      }
    }
    setIsScanning(true);
  };

  const onBarcodeScanned = ({ data }) => {
    setIsScanning(false);
    const matched = products.find((p) => p.sku === data);
    if (matched) {
      addItemToInvoice(matched);
      Alert.alert('Item Added', `${matched.name} added to bill`);
    } else {
      Alert.alert('Not Found', `No item matching barcode: ${data}`);
    }
  };

  return (
    <SafeAreaView style={styles.container} edges={['top', 'left', 'right']}>
      {/* Top Header with Back Arrow */}
      <View style={styles.header}>
        <TouchableOpacity
          style={styles.backBtn}
          onPress={() => navigation.goBack()}
          hitSlop={{ top: 10, bottom: 10, left: 10, right: 10 }}
        >
          <Ionicons name="arrow-back" size={24} color="#1E293B" />
        </TouchableOpacity>
        <Text style={styles.headerTitle}>Create Sales Invoice</Text>
        <TouchableOpacity
          style={styles.scanBtnHeader}
          onPress={startBarcodeScanner}
          activeOpacity={0.8}
        >
          <Ionicons name="barcode-outline" size={22} color="#2563EB" />
        </TouchableOpacity>
      </View>

      {loading ? (
        <View style={styles.center}>
          <ActivityIndicator size="large" color={Colors.primary} />
          <Text style={{ marginTop: 10, color: Colors.textSecondary }}>Loading billing info...</Text>
        </View>
      ) : (
        <ScrollView
          contentContainerStyle={styles.scroll}
          showsVerticalScrollIndicator={false}
          keyboardShouldPersistTaps="handled"
        >
          {/* Customer Selection */}
          <Text style={styles.sectionHeader}>Customer / Party</Text>
          <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginBottom: 16 }}>
            {customers.map((c) => {
              const isSelected = selectedCustomer?.id === c.id;
              return (
                <TouchableOpacity
                  key={c.id}
                  style={[styles.customerChip, isSelected && styles.customerChipActive]}
                  onPress={() => setSelectedCustomer(c)}
                >
                  <Text style={[styles.customerChipText, isSelected && { color: '#FFFFFF', fontWeight: '700' }]}>
                    {c.customerName}
                  </Text>
                </TouchableOpacity>
              );
            })}
          </ScrollView>

          {/* Billed Items Section */}
          <View style={styles.sectionHeaderRow}>
            <Text style={styles.sectionHeader}>Items ({selectedItems.length})</Text>
            <TouchableOpacity
              style={styles.addItemBtn}
              onPress={() => setIsPickerVisible(true)}
              activeOpacity={0.8}
            >
              <Ionicons name="add" size={16} color="#FFFFFF" style={{ marginRight: 2 }} />
              <Text style={styles.addItemBtnText}>Add Item</Text>
            </TouchableOpacity>
          </View>

          {selectedItems.length === 0 ? (
            <TouchableOpacity
              style={styles.emptyItemBox}
              onPress={() => setIsPickerVisible(true)}
              activeOpacity={0.7}
            >
              <Ionicons name="cart-outline" size={32} color="#94A3B8" />
              <Text style={styles.emptyItemText}>Tap to select items or scan barcode</Text>
            </TouchableOpacity>
          ) : (
            selectedItems.map((item) => (
              <View key={item.productId} style={styles.itemRowCard}>
                <View style={{ flex: 1 }}>
                  <Text style={styles.itemName}>{item.name}</Text>
                  <Text style={styles.itemPrice}>₹{item.unitPrice} each • GST {item.gstRate}%</Text>
                </View>
                <View style={styles.qtyControl}>
                  <TouchableOpacity
                    style={styles.qtyBtn}
                    onPress={() => updateItemQty(item.productId, -1)}
                  >
                    <Ionicons name="remove" size={16} color="#1E293B" />
                  </TouchableOpacity>
                  <Text style={styles.qtyText}>{item.quantity}</Text>
                  <TouchableOpacity
                    style={styles.qtyBtn}
                    onPress={() => updateItemQty(item.productId, 1)}
                  >
                    <Ionicons name="add" size={16} color="#1E293B" />
                  </TouchableOpacity>
                </View>
                <Text style={styles.itemTotal}>
                  ₹{(item.unitPrice * item.quantity).toLocaleString('en-IN')}
                </Text>
              </View>
            ))
          )}

          {/* Invoice Summary */}
          <Text style={[styles.sectionHeader, { marginTop: 22 }]}>Payment & Summary</Text>
          <View style={styles.summaryCard}>
            <View style={styles.summaryRow}>
              <Text style={styles.summaryLabel}>Subtotal</Text>
              <Text style={styles.summaryValue}>₹{calculateSubtotal().toLocaleString('en-IN')}</Text>
            </View>
            <View style={styles.summaryRow}>
              <Text style={styles.summaryLabel}>Estimated GST Tax</Text>
              <Text style={styles.summaryValue}>₹{calculateTax().toFixed(2)}</Text>
            </View>
            <View style={[styles.summaryRow, styles.grandTotalRow]}>
              <Text style={styles.grandTotalLabel}>Grand Total</Text>
              <Text style={styles.grandTotalValue}>₹{calculateGrandTotal().toFixed(2)}</Text>
            </View>
          </View>

          {/* Payment Mode */}
          <Text style={styles.label}>Payment Mode</Text>
          <View style={styles.modeRow}>
            {['Cash', 'UPI', 'Bank', 'Credit'].map((mode) => (
              <TouchableOpacity
                key={mode}
                style={[styles.modeChip, paymentMode === mode && styles.modeChipActive]}
                onPress={() => setPaymentMode(mode)}
              >
                <Text style={[styles.modeChipText, paymentMode === mode && { color: '#FFFFFF' }]}>
                  {mode}
                </Text>
              </TouchableOpacity>
            ))}
          </View>

          <Text style={styles.label}>Paid Amount (₹)</Text>
          <TextInput
            style={styles.input}
            placeholder={`Full amount: ₹${calculateGrandTotal().toFixed(0)}`}
            placeholderTextColor="#94A3B8"
            keyboardType="numeric"
            value={paidAmount}
            onChangeText={setPaidAmount}
          />

          <Text style={styles.label}>Invoice Notes (Optional)</Text>
          <TextInput
            style={styles.input}
            placeholder="e.g. Delivered with bill"
            placeholderTextColor="#94A3B8"
            value={notes}
            onChangeText={setNotes}
          />

          {/* Final Submit Button */}
          <TouchableOpacity
            style={[styles.saveBtn, submitting && { opacity: 0.7 }]}
            onPress={handleSaveInvoice}
            disabled={submitting}
            activeOpacity={0.85}
          >
            {submitting ? (
              <ActivityIndicator color="#FFFFFF" />
            ) : (
              <>
                <Ionicons name="checkmark-done" size={20} color="#FFFFFF" style={{ marginRight: 8 }} />
                <Text style={styles.saveBtnText}>Save & Generate Invoice</Text>
              </>
            )}
          </TouchableOpacity>
        </ScrollView>
      )}

      {/* Select Item Modal */}
      <Modal visible={isPickerVisible} animationType="slide">
        <SafeAreaView style={{ flex: 1, backgroundColor: '#FFFFFF' }} edges={['top', 'left', 'right', 'bottom']}>
          <View style={styles.modalHeader}>
            <Text style={styles.modalTitle}>Select Item to Bill</Text>
            <TouchableOpacity onPress={() => setIsPickerVisible(false)}>
              <Text style={styles.cancelText}>Done</Text>
            </TouchableOpacity>
          </View>
          <FlatList
            data={products}
            keyExtractor={(p) => p.id?.toString()}
            renderItem={({ item }) => (
              <TouchableOpacity
                style={styles.pickerItemCard}
                onPress={() => addItemToInvoice(item)}
              >
                <View>
                  <Text style={styles.pickerItemName}>{item.name}</Text>
                  <Text style={styles.pickerItemStock}>Stock: {item.currentStock || 0} Pcs</Text>
                </View>
                <View style={{ alignItems: 'flex-end' }}>
                  <Text style={styles.pickerItemPrice}>₹{item.sellingPrice}</Text>
                  <Text style={styles.addPill}>+ Add</Text>
                </View>
              </TouchableOpacity>
            )}
            contentContainerStyle={{ padding: 16 }}
            ListEmptyComponent={
              <View style={styles.center}>
                <Text style={{ color: '#94A3B8', marginTop: 40 }}>No products available. Add items in Items tab.</Text>
              </View>
            }
          />
        </SafeAreaView>
      </Modal>

      {/* Barcode Scanner Modal */}
      <Modal visible={isScanning} animationType="slide">
        <View style={{ flex: 1 }}>
          <CameraView
            style={StyleSheet.absoluteFillObject}
            barcodeScannerSettings={{
              barcodeTypes: ['qr', 'ean13', 'ean8', 'upc_a', 'code128', 'code39'],
            }}
            onBarcodeScanned={onBarcodeScanned}
          />
          <SafeAreaView style={styles.scannerOverlay}>
            <TouchableOpacity style={styles.closeScanBtn} onPress={() => setIsScanning(false)}>
              <Ionicons name="close" size={24} color="#FFFFFF" />
            </TouchableOpacity>
            <View style={styles.scanTargetBox} />
            <Text style={styles.scanPromptText}>Point camera at Barcode</Text>
          </SafeAreaView>
        </View>
      </Modal>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#F8FAFC',
  },
  header: {
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
    paddingHorizontal: 16,
    paddingVertical: 12,
    backgroundColor: '#FFFFFF',
    borderBottomWidth: 1,
    borderBottomColor: '#E2E8F0',
  },
  backBtn: {
    padding: 6,
    borderRadius: 8,
  },
  headerTitle: {
    fontSize: 17,
    fontWeight: '800',
    color: '#0F172A',
  },
  scanBtnHeader: {
    padding: 6,
    borderRadius: 8,
  },
  center: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  scroll: {
    padding: 16,
    paddingBottom: 40,
  },
  sectionHeader: {
    fontSize: 15,
    fontWeight: '800',
    color: '#1E293B',
    marginBottom: 10,
  },
  sectionHeaderRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginBottom: 10,
  },
  addItemBtn: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#2563EB',
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 8,
  },
  addItemBtnText: {
    color: '#FFFFFF',
    fontSize: 13,
    fontWeight: '700',
  },
  customerChip: {
    paddingHorizontal: 16,
    paddingVertical: 8,
    borderRadius: 20,
    backgroundColor: '#FFFFFF',
    borderWidth: 1,
    borderColor: '#E2E8F0',
    marginRight: 8,
  },
  customerChipActive: {
    backgroundColor: '#2563EB',
    borderColor: '#2563EB',
  },
  customerChipText: {
    fontSize: 13,
    color: '#334155',
    fontWeight: '600',
  },
  emptyItemBox: {
    backgroundColor: '#FFFFFF',
    borderWidth: 1,
    borderStyle: 'dashed',
    borderColor: '#CBD5E1',
    borderRadius: 12,
    paddingVertical: 24,
    alignItems: 'center',
    justifyContent: 'center',
  },
  emptyItemText: {
    fontSize: 13,
    color: '#64748B',
    fontWeight: '600',
    marginTop: 8,
  },
  itemRowCard: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#FFFFFF',
    padding: 12,
    borderRadius: 12,
    marginBottom: 8,
    borderWidth: 1,
    borderColor: '#E2E8F0',
  },
  itemName: {
    fontSize: 14,
    fontWeight: '700',
    color: '#0F172A',
  },
  itemPrice: {
    fontSize: 12,
    color: '#64748B',
    marginTop: 2,
  },
  qtyControl: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#F1F5F9',
    borderRadius: 8,
    paddingHorizontal: 6,
    paddingVertical: 4,
    marginHorizontal: 10,
  },
  qtyBtn: {
    padding: 4,
  },
  qtyText: {
    fontSize: 14,
    fontWeight: '700',
    paddingHorizontal: 8,
  },
  itemTotal: {
    fontSize: 14,
    fontWeight: '800',
    color: '#0F172A',
  },
  summaryCard: {
    backgroundColor: '#FFFFFF',
    borderRadius: 12,
    padding: 14,
    borderWidth: 1,
    borderColor: '#E2E8F0',
    marginBottom: 16,
  },
  summaryRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    paddingVertical: 6,
  },
  summaryLabel: {
    fontSize: 13,
    color: '#64748B',
  },
  summaryValue: {
    fontSize: 14,
    fontWeight: '600',
    color: '#0F172A',
  },
  grandTotalRow: {
    borderTopWidth: 1,
    borderTopColor: '#E2E8F0',
    marginTop: 6,
    paddingTop: 10,
  },
  grandTotalLabel: {
    fontSize: 16,
    fontWeight: '800',
    color: '#0F172A',
  },
  grandTotalValue: {
    fontSize: 18,
    fontWeight: '800',
    color: '#10B981',
  },
  label: {
    fontSize: 13,
    fontWeight: '700',
    color: '#334155',
    marginBottom: 8,
    marginTop: 4,
  },
  modeRow: {
    flexDirection: 'row',
    gap: 8,
    marginBottom: 14,
  },
  modeChip: {
    paddingHorizontal: 14,
    paddingVertical: 8,
    borderRadius: 8,
    backgroundColor: '#F1F5F9',
    borderWidth: 1,
    borderColor: '#E2E8F0',
  },
  modeChipActive: {
    backgroundColor: '#2563EB',
    borderColor: '#2563EB',
  },
  modeChipText: {
    fontSize: 13,
    fontWeight: '600',
    color: '#475569',
  },
  input: {
    backgroundColor: '#FFFFFF',
    borderWidth: 1,
    borderColor: '#E2E8F0',
    borderRadius: 10,
    height: 48,
    paddingHorizontal: 14,
    fontSize: 14,
    color: '#0F172A',
    marginBottom: 12,
  },
  saveBtn: {
    flexDirection: 'row',
    backgroundColor: '#10B981',
    height: 52,
    borderRadius: 12,
    justifyContent: 'center',
    alignItems: 'center',
    marginTop: 20,
    shadowColor: '#10B981',
    shadowOffset: { width: 0, height: 3 },
    shadowOpacity: 0.25,
    shadowRadius: 6,
    elevation: 3,
  },
  saveBtnText: {
    color: '#FFFFFF',
    fontSize: 15,
    fontWeight: '700',
  },
  modalHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingHorizontal: 16,
    paddingVertical: 14,
    borderBottomWidth: 1,
    borderBottomColor: '#E2E8F0',
  },
  modalTitle: {
    fontSize: 16,
    fontWeight: '800',
    color: '#0F172A',
  },
  cancelText: {
    fontSize: 14,
    color: '#2563EB',
    fontWeight: '700',
  },
  pickerItemCard: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingVertical: 12,
    borderBottomWidth: 1,
    borderBottomColor: '#F1F5F9',
  },
  pickerItemName: {
    fontSize: 15,
    fontWeight: '700',
    color: '#0F172A',
  },
  pickerItemStock: {
    fontSize: 12,
    color: '#64748B',
    marginTop: 2,
  },
  pickerItemPrice: {
    fontSize: 15,
    fontWeight: '800',
    color: '#0F172A',
  },
  addPill: {
    color: '#2563EB',
    fontWeight: '700',
    fontSize: 12,
    marginTop: 2,
  },
  scannerOverlay: {
    flex: 1,
    justifyContent: 'space-between',
    alignItems: 'center',
    padding: 24,
  },
  closeScanBtn: {
    alignSelf: 'flex-start',
    backgroundColor: 'rgba(0,0,0,0.6)',
    padding: 8,
    borderRadius: 20,
  },
  scanTargetBox: {
    width: 240,
    height: 240,
    borderWidth: 2,
    borderColor: '#10B981',
    borderRadius: 16,
    backgroundColor: 'transparent',
  },
  scanPromptText: {
    color: '#FFFFFF',
    fontSize: 14,
    fontWeight: '700',
    backgroundColor: 'rgba(0,0,0,0.6)',
    paddingHorizontal: 16,
    paddingVertical: 8,
    borderRadius: 16,
  },
});
