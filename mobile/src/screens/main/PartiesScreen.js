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
import { Colors } from '../../constants/theme';
import api from '../../services/api';

export default function PartiesScreen({ navigation }) {
  const [activeTab, setActiveTab] = useState('CUSTOMERS'); // 'CUSTOMERS' or 'SUPPLIERS'
  const [parties, setParties] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [saving, setSaving] = useState(false);

  // Form State
  const [partyName, setPartyName] = useState('');
  const [mobile, setMobile] = useState('');
  const [city, setCity] = useState('');
  const [gstNumber, setGstNumber] = useState('');

  useEffect(() => {
    loadParties();
  }, [activeTab]);

  const loadParties = async () => {
    setLoading(true);
    try {
      const endpoint = activeTab === 'CUSTOMERS' ? '/api/v1/customers' : '/api/v1/suppliers';
      const res = await api.get(endpoint);
      if (res.data?.data) {
        setParties(res.data.data);
      }
    } catch (e) {
      console.log('Error loading parties:', e);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateParty = async () => {
    if (!partyName.trim()) {
      Alert.alert('Required', activeTab === 'CUSTOMERS' ? 'Customer name is required' : 'Supplier name is required');
      return;
    }
    if (!mobile.trim() || mobile.length < 10) {
      Alert.alert('Required', 'Valid 10-digit mobile number is required');
      return;
    }

    setSaving(true);
    try {
      if (activeTab === 'CUSTOMERS') {
        const payload = {
          customerName: partyName,
          mobileNumber: mobile,
          city: city || 'City',
          gstNumber: gstNumber || '',
          state: 'State',
          address: 'Address',
          pincode: '000000',
        };
        const res = await api.post('/api/v1/customers', payload);
        if (res.data?.data || res.data?.success) {
          Alert.alert('Success', 'Customer added to Khata successfully!');
          resetForm();
          loadParties();
        } else {
          Alert.alert('Error', res.data?.message || 'Could not add customer');
        }
      } else {
        const payload = {
          supplierName: partyName,
          mobileNumber: mobile,
          city: city || 'City',
          gstNumber: gstNumber || '',
          address: 'Address',
        };
        const res = await api.post('/api/v1/suppliers', payload);
        if (res.data?.data || res.data?.success) {
          Alert.alert('Success', 'Supplier added successfully!');
          resetForm();
          loadParties();
        } else {
          Alert.alert('Error', res.data?.message || 'Could not add supplier');
        }
      }
    } catch (e) {
      Alert.alert('Error', e.response?.data?.message || e.message);
    } finally {
      setSaving(false);
    }
  };

  const resetForm = () => {
    setIsModalOpen(false);
    setPartyName('');
    setMobile('');
    setCity('');
    setGstNumber('');
  };

  const renderPartyItem = ({ item }) => {
    const name = item.customerName || item.supplierName || 'Party';
    const mobileNo = item.mobileNumber || 'N/A';
    const due = item.balanceAmount != null ? Number(item.balanceAmount) : 0;
    const isCustomer = activeTab === 'CUSTOMERS';

    return (
      <View style={styles.partyCard}>
        <View style={styles.cardLeft}>
          <View style={[styles.avatar, { backgroundColor: isCustomer ? '#EFF6FF' : '#FEF3C7' }]}>
            <Text style={[styles.avatarText, { color: isCustomer ? '#2563EB' : '#D97706' }]}>
              {name.charAt(0).toUpperCase()}
            </Text>
          </View>
          <View style={{ marginLeft: 12 }}>
            <Text style={styles.partyName}>{name}</Text>
            <Text style={styles.metaText}>📱 +91 {mobileNo} {item.city ? `• ${item.city}` : ''}</Text>
          </View>
        </View>

        <View style={{ alignItems: 'flex-end' }}>
          <Text style={[styles.balanceDue, { color: due > 0 ? (isCustomer ? '#10B981' : '#EF4444') : '#64748B' }]}>
            ₹{due.toLocaleString('en-IN')}
          </Text>
          <Text style={styles.balanceLabel}>
            {isCustomer ? (due > 0 ? 'To Collect' : 'Settled') : (due > 0 ? 'To Pay' : 'Settled')}
          </Text>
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
        <Text style={styles.headerTitle}>Parties & Khata</Text>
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

      {/* Segmented Tabs: Customers vs Suppliers */}
      <View style={styles.tabBar}>
        <TouchableOpacity
          style={[styles.tabItem, activeTab === 'CUSTOMERS' && styles.tabItemActive]}
          onPress={() => setActiveTab('CUSTOMERS')}
        >
          <Ionicons
            name="people"
            size={18}
            color={activeTab === 'CUSTOMERS' ? '#2563EB' : '#64748B'}
            style={{ marginRight: 6 }}
          />
          <Text style={[styles.tabText, activeTab === 'CUSTOMERS' && styles.tabTextActive]}>
            Customers (ग्राहक)
          </Text>
        </TouchableOpacity>

        <TouchableOpacity
          style={[styles.tabItem, activeTab === 'SUPPLIERS' && styles.tabItemActive]}
          onPress={() => setActiveTab('SUPPLIERS')}
        >
          <Ionicons
            name="business"
            size={18}
            color={activeTab === 'SUPPLIERS' ? '#2563EB' : '#64748B'}
            style={{ marginRight: 6 }}
          />
          <Text style={[styles.tabText, activeTab === 'SUPPLIERS' && styles.tabTextActive]}>
            Suppliers (सप्लायर)
          </Text>
        </TouchableOpacity>
      </View>

      {/* Parties List */}
      {loading ? (
        <View style={styles.center}>
          <ActivityIndicator size="large" color={Colors.primary} />
          <Text style={{ marginTop: 10, color: Colors.textSecondary }}>Loading Parties...</Text>
        </View>
      ) : (
        <FlatList
          data={parties}
          keyExtractor={(item) => item.id?.toString()}
          renderItem={renderPartyItem}
          contentContainerStyle={styles.list}
          ListEmptyComponent={
            <View style={styles.emptyContainer}>
              <Ionicons name="people-outline" size={48} color="#CBD5E1" />
              <Text style={styles.emptyTitle}>
                No {activeTab === 'CUSTOMERS' ? 'Customers' : 'Suppliers'} Added Yet
              </Text>
              <Text style={styles.emptySubtitle}>Tap the '+' button at the top to add to your Khata</Text>
            </View>
          }
        />
      )}

      {/* Add Party Modal */}
      <Modal visible={isModalOpen} animationType="slide" transparent={false}>
        <SafeAreaView style={{ flex: 1, backgroundColor: '#FFFFFF' }} edges={['top', 'left', 'right', 'bottom']}>
          <View style={styles.modalHeader}>
            <Text style={styles.modalTitle}>
              {activeTab === 'CUSTOMERS' ? 'Add New Customer (Party)' : 'Add New Supplier'}
            </Text>
            <TouchableOpacity onPress={resetForm} hitSlop={{ top: 10, bottom: 10, left: 10, right: 10 }}>
              <Text style={styles.cancelText}>Cancel</Text>
            </TouchableOpacity>
          </View>

          <ScrollView contentContainerStyle={{ padding: 18, paddingBottom: 40 }} keyboardShouldPersistTaps="handled">
            <Text style={styles.label}>
              {activeTab === 'CUSTOMERS' ? 'Customer / Shop Name *' : 'Supplier / Firm Name *'}
            </Text>
            <TextInput
              style={styles.input}
              placeholder="e.g. Ramesh General Store"
              placeholderTextColor="#94A3B8"
              value={partyName}
              onChangeText={setPartyName}
            />

            <Text style={styles.label}>Mobile Number *</Text>
            <TextInput
              style={styles.input}
              placeholder="e.g. 9876543210"
              placeholderTextColor="#94A3B8"
              keyboardType="phone-pad"
              value={mobile}
              onChangeText={setMobile}
            />

            <Text style={styles.label}>City (Optional)</Text>
            <TextInput
              style={styles.input}
              placeholder="e.g. Baripada"
              placeholderTextColor="#94A3B8"
              value={city}
              onChangeText={setCity}
            />

            <Text style={styles.label}>GSTIN Number (Optional)</Text>
            <TextInput
              style={styles.input}
              placeholder="e.g. 21ABCDE1234F1Z5"
              placeholderTextColor="#94A3B8"
              autoCapitalize="characters"
              value={gstNumber}
              onChangeText={setGstNumber}
            />

            <TouchableOpacity
              style={[styles.saveBtn, saving && { opacity: 0.7 }]}
              onPress={handleCreateParty}
              disabled={saving}
              activeOpacity={0.8}
            >
              {saving ? (
                <ActivityIndicator color="#FFFFFF" />
              ) : (
                <Text style={styles.saveBtnText}>Save Party to Khata</Text>
              )}
            </TouchableOpacity>
          </ScrollView>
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
  tabBar: {
    flexDirection: 'row',
    backgroundColor: '#FFFFFF',
    padding: 6,
    marginHorizontal: 16,
    marginVertical: 12,
    borderRadius: 12,
    borderWidth: 1,
    borderColor: '#E2E8F0',
  },
  tabItem: {
    flex: 1,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'center',
    paddingVertical: 10,
    borderRadius: 8,
  },
  tabItemActive: {
    backgroundColor: '#EFF6FF',
  },
  tabText: {
    fontSize: 13,
    fontWeight: '600',
    color: '#64748B',
  },
  tabTextActive: {
    color: '#2563EB',
    fontWeight: '700',
  },
  center: {
    flex: 1,
    justifyContent: 'center',
    alignItems: 'center',
  },
  list: {
    paddingHorizontal: 16,
    paddingBottom: 24,
  },
  partyCard: {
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
  avatarText: {
    fontSize: 18,
    fontWeight: '800',
  },
  partyName: {
    fontSize: 15,
    fontWeight: '700',
    color: '#0F172A',
  },
  metaText: {
    fontSize: 12,
    color: '#64748B',
    marginTop: 2,
  },
  balanceDue: {
    fontSize: 15,
    fontWeight: '800',
  },
  balanceLabel: {
    fontSize: 11,
    color: '#94A3B8',
    fontWeight: '600',
    marginTop: 2,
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
    marginTop: 6,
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
    backgroundColor: '#2563EB',
    height: 52,
    borderRadius: 12,
    justifyContent: 'center',
    alignItems: 'center',
    marginTop: 20,
    shadowColor: '#2563EB',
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
});
