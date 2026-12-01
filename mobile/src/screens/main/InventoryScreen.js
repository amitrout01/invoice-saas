import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  FlatList,
  TouchableOpacity,
  TextInput,
  Modal,
  Alert,
  ActivityIndicator,
  ScrollView,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { CameraView, useCameraPermissions } from 'expo-camera';
import { Colors } from '../../constants/theme';
import api from '../../services/api';

export default function InventoryScreen({ navigation }) {
  const [items, setItems] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [saving, setSaving] = useState(false);

  // New Item State
  const [productName, setProductName] = useState('');
  const [sku, setSku] = useState('');
  const [sellingPrice, setSellingPrice] = useState('');
  const [costPrice, setCostPrice] = useState('');
  const [currentStock, setCurrentStock] = useState('');
  const [gstPercentage, setGstPercentage] = useState('5');
  const [isScanning, setIsScanning] = useState(false);

  const [permission, requestPermission] = useCameraPermissions();

  useEffect(() => {
    loadInventory();
  }, []);

  const loadInventory = async () => {
    setLoading(true);
    try {
      const res = await api.get('/api/v1/products');
      if (res.data?.data) {
        setItems(res.data.data);
      }
    } catch (e) {
      console.log('Error loading products:', e);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateProduct = async () => {
    if (!productName.trim() || !sellingPrice.trim()) {
      Alert.alert('Required', 'Product Name and Selling Price are required');
      return;
    }

    setSaving(true);
    try {
      const payload = {
        name: productName,
        sku: sku || ('SKU-' + Date.now().toString().slice(-6)),
        sellingPrice: parseFloat(sellingPrice),
        costPrice: costPrice ? parseFloat(costPrice) : 0,
        currentStock: currentStock ? parseInt(currentStock) : 0,
        gstRate: parseFloat(gstPercentage) || 0,
        unit: 'Pcs',
        minStockLevel: 5,
      };

      const res = await api.post('/api/v1/products', payload);
      if (res.data?.data || res.data?.success) {
        Alert.alert('Success', 'Product added to inventory successfully!');
        resetForm();
        loadInventory();
      } else {
        Alert.alert('Error', res.data?.message || 'Could not add product');
      }
    } catch (e) {
      Alert.alert('Error', e.response?.data?.message || e.message);
    } finally {
      setSaving(false);
    }
  };

  const resetForm = () => {
    setIsModalOpen(false);
    setProductName('');
    setSku('');
    setSellingPrice('');
    setCostPrice('');
    setCurrentStock('');
    setGstPercentage('5');
    setIsScanning(false);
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
    setSku(data);
    Alert.alert('Barcode Scanned', `Scanned Code: ${data}`);
  };

  const renderProductItem = ({ item }) => {
    const isLowStock = item.currentStock <= (item.minStockLevel || 5);
    return (
      <View style={styles.card}>
        <View style={styles.cardLeft}>
          <View style={[styles.avatar, { backgroundColor: isLowStock ? '#FEF2F2' : '#ECFDF5' }]}>
            <Ionicons name="cube" size={20} color={isLowStock ? '#EF4444' : '#10B981'} />
          </View>
          <View style={{ marginLeft: 12 }}>
            <Text style={styles.productName}>{item.name}</Text>
            <Text style={styles.skuText}>Barcode/SKU: {item.sku || 'N/A'}</Text>
            <Text style={styles.stockText}>
              Stock: <Text style={{ fontWeight: '800', color: isLowStock ? '#EF4444' : '#0F172A' }}>{item.currentStock || 0} {item.unit || 'Pcs'}</Text>
              {isLowStock ? ' (Low Stock)' : ''}
            </Text>
          </View>
        </View>

        <View style={{ alignItems: 'flex-end' }}>
          <Text style={styles.price}>₹{Number(item.sellingPrice || 0).toLocaleString('en-IN')}</Text>
          <Text style={styles.costPrice}>Cost: ₹{Number(item.costPrice || 0).toLocaleString('en-IN')}</Text>
          <Text style={styles.gstBadge}>GST {item.gstRate || 0}%</Text>
        </View>
      </View>
    );
  };

  return (
    <SafeAreaView style={styles.container} edges={['top', 'left', 'right']}>
      {/* Header with Back Arrow */}
      <View style={styles.header}>
        {navigation.canGoBack() ? (
          <TouchableOpacity
            style={styles.backBtn}
            onPress={() => navigation.goBack()}
            hitSlop={{ top: 10, bottom: 10, left: 10, right: 10 }}
          >
            <Ionicons name="arrow-back" size={24} color="#1E293B" />
          </TouchableOpacity>
        ) : (
          <View style={{ width: 24 }} />
        )}
        <Text style={styles.headerTitle}>Items & Inventory</Text>
        <TouchableOpacity
          style={styles.addBtn}
          onPress={() => {
            resetForm();
            setIsModalOpen(true);
          }}
          activeOpacity={0.8}
        >
          <Ionicons name="add" size={22} color="#FFFFFF" />
        </TouchableOpacity>
      </View>

      {/* Inventory List */}
      {loading ? (
        <View style={styles.center}>
          <ActivityIndicator size="large" color={Colors.primary} />
          <Text style={{ marginTop: 10, color: Colors.textSecondary }}>Loading Stock Items...</Text>
        </View>
      ) : (
        <FlatList
          data={items}
          keyExtractor={(item) => item.id?.toString()}
          renderItem={renderProductItem}
          contentContainerStyle={styles.list}
          ListEmptyComponent={
            <View style={styles.emptyContainer}>
              <Ionicons name="cube-outline" size={48} color="#CBD5E1" />
              <Text style={styles.emptyTitle}>No Products Found in Inventory</Text>
              <Text style={styles.emptySubtitle}>Tap the '+' button at the top to add items</Text>
            </View>
          }
        />
      )}

      {/* Add Product Modal */}
      <Modal visible={isModalOpen} animationType="slide" transparent={false}>
        <SafeAreaView style={{ flex: 1, backgroundColor: '#FFFFFF' }} edges={['top', 'left', 'right', 'bottom']}>
          {isScanning ? (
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
                <Text style={styles.scanPromptText}>Point camera at Product Barcode</Text>
              </SafeAreaView>
            </View>
          ) : (
            <>
              <View style={styles.modalHeader}>
                <Text style={styles.modalTitle}>Add Product / Item</Text>
                <TouchableOpacity onPress={resetForm} hitSlop={{ top: 10, bottom: 10, left: 10, right: 10 }}>
                  <Text style={styles.cancelText}>Cancel</Text>
                </TouchableOpacity>
              </View>

              <ScrollView contentContainerStyle={{ padding: 18, paddingBottom: 40 }} keyboardShouldPersistTaps="handled">
                <Text style={styles.label}>Product / Item Name *</Text>
                <TextInput
                  style={styles.input}
                  placeholder="e.g. Basmati Rice 10kg"
                  placeholderTextColor="#94A3B8"
                  value={productName}
                  onChangeText={setProductName}
                />

                <Text style={styles.label}>Barcode / SKU Code</Text>
                <View style={styles.barcodeRow}>
                  <TextInput
                    style={[styles.input, { flex: 1, marginBottom: 0 }]}
                    placeholder="e.g. 8901023018145"
                    placeholderTextColor="#94A3B8"
                    value={sku}
                    onChangeText={setSku}
                  />
                  <TouchableOpacity style={styles.scanBtn} onPress={startBarcodeScanner} activeOpacity={0.8}>
                    <Ionicons name="barcode-outline" size={20} color="#FFFFFF" style={{ marginRight: 4 }} />
                    <Text style={styles.scanBtnText}>Scan</Text>
                  </TouchableOpacity>
                </View>

                <View style={[styles.row, { marginTop: 12 }]}>
                  <View style={{ flex: 1, marginRight: 8 }}>
                    <Text style={styles.label}>Selling Price (₹) *</Text>
                    <TextInput
                      style={styles.input}
                      placeholder="e.g. 400"
                      placeholderTextColor="#94A3B8"
                      keyboardType="numeric"
                      value={sellingPrice}
                      onChangeText={setSellingPrice}
                    />
                  </View>
                  <View style={{ flex: 1, marginLeft: 8 }}>
                    <Text style={styles.label}>Cost Price (₹)</Text>
                    <TextInput
                      style={styles.input}
                      placeholder="e.g. 320"
                      placeholderTextColor="#94A3B8"
                      keyboardType="numeric"
                      value={costPrice}
                      onChangeText={setCostPrice}
                    />
                  </View>
                </View>

                <View style={styles.row}>
                  <View style={{ flex: 1, marginRight: 8 }}>
                    <Text style={styles.label}>Opening Stock Qty</Text>
                    <TextInput
                      style={styles.input}
                      placeholder="e.g. 50"
                      placeholderTextColor="#94A3B8"
                      keyboardType="numeric"
                      value={currentStock}
                      onChangeText={setCurrentStock}
                    />
                  </View>
                  <View style={{ flex: 1, marginLeft: 8 }}>
                    <Text style={styles.label}>GST Rate (%)</Text>
                    <TextInput
                      style={styles.input}
                      placeholder="e.g. 5, 12, 18"
                      placeholderTextColor="#94A3B8"
                      keyboardType="numeric"
                      value={gstPercentage}
                      onChangeText={setGstPercentage}
                    />
                  </View>
                </View>

                <TouchableOpacity
                  style={[styles.saveBtn, saving && { opacity: 0.7 }]}
                  onPress={handleCreateProduct}
                  disabled={saving}
                  activeOpacity={0.8}
                >
                  {saving ? (
                    <ActivityIndicator color="#FFFFFF" />
                  ) : (
                    <Text style={styles.saveBtnText}>Save Product to Inventory</Text>
                  )}
                </TouchableOpacity>
              </ScrollView>
            </>
          )}
        </SafeAreaView>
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
  addBtn: {
    width: 36,
    height: 36,
    borderRadius: 18,
    backgroundColor: '#2563EB',
    justifyContent: 'center',
    alignItems: 'center',
  },
  center: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  list: {
    padding: 16,
    paddingBottom: 24,
  },
  card: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    backgroundColor: '#FFFFFF',
    borderRadius: 12,
    padding: 14,
    marginBottom: 10,
    borderWidth: 1,
    borderColor: '#E2E8F0',
  },
  cardLeft: {
    flexDirection: 'row',
    alignItems: 'center',
    flex: 1,
  },
  avatar: {
    width: 42,
    height: 42,
    borderRadius: 21,
    justifyContent: 'center',
    alignItems: 'center',
  },
  productName: {
    fontSize: 15,
    fontWeight: '700',
    color: '#0F172A',
  },
  skuText: {
    fontSize: 11,
    color: '#64748B',
    marginTop: 2,
  },
  stockText: {
    fontSize: 12,
    color: '#475569',
    marginTop: 2,
  },
  price: {
    fontSize: 16,
    fontWeight: '800',
    color: '#0F172A',
  },
  costPrice: {
    fontSize: 11,
    color: '#94A3B8',
    marginTop: 2,
  },
  gstBadge: {
    fontSize: 10,
    color: '#2563EB',
    backgroundColor: '#EFF6FF',
    paddingHorizontal: 6,
    paddingVertical: 2,
    borderRadius: 4,
    marginTop: 3,
    fontWeight: '700',
  },
  emptyContainer: {
    alignItems: 'center',
    marginTop: 60,
    paddingHorizontal: 20,
  },
  emptyTitle: {
    fontSize: 16,
    fontWeight: '700',
    color: '#475569',
    marginTop: 12,
  },
  emptySubtitle: {
    fontSize: 13,
    color: '#94A3B8',
    textAlign: 'center',
    marginTop: 6,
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
    color: '#EF4444',
    fontWeight: '700',
  },
  label: {
    fontSize: 13,
    fontWeight: '700',
    color: '#334155',
    marginBottom: 8,
    marginTop: 4,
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
  barcodeRow: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  scanBtn: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: '#2563EB',
    height: 48,
    paddingHorizontal: 14,
    borderRadius: 10,
  },
  scanBtnText: {
    color: '#FFFFFF',
    fontSize: 13,
    fontWeight: '700',
  },
  row: {
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  saveBtn: {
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
