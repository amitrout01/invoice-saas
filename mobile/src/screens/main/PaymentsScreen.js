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
  Platform,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { Colors } from '../../constants/theme';
import api from '../../services/api';

export default function PaymentsScreen({ navigation, route }) {
  const [activeTab, setActiveTab] = useState(route?.params?.initialType === 'PAYMENT_OUT' ? 'PAYMENT_OUT' : 'PAYMENT_IN');
  const [payments, setPayments] = useState([]);
  const [customers, setCustomers] = useState([]);
  const [suppliers, setSuppliers] = useState([]);
  const [loading, setLoading] = useState(false);
  const [isModalOpen, setIsModalOpen] = useState(false);
  const [saving, setSaving] = useState(false);

  // Form State
  const [selectedParty, setSelectedParty] = useState(null);
  const [amount, setAmount] = useState('');
  const [paymentMode, setPaymentMode] = useState('UPI');
  const [referenceNumber, setReferenceNumber] = useState('');
  const [notes, setNotes] = useState('');

  useEffect(() => {
    loadPayments();
    loadCustomers();
    loadSuppliers();
  }, [activeTab]);

  const loadPayments = async () => {
    setLoading(true);
    try {
      const res = await api.get(`/api/v1/payments?type=${activeTab}`);
      if (res.data?.data) {
        setPayments(res.data.data);
      }
    } catch (e) {
      console.log('Error loading payments:', e);
    } finally {
      setLoading(false);
    }
  };

  const loadCustomers = async () => {
    try {
      const res = await api.get('/api/v1/customers');
      if (res.data?.data) setCustomers(res.data.data);
    } catch (e) {
      console.log('Error loading customers:', e);
    }
  };

  const loadSuppliers = async () => {
    try {
      const res = await api.get('/api/v1/suppliers');
      if (res.data?.data) setSuppliers(res.data.data);
    } catch (e) {
      console.log('Error loading suppliers:', e);
    }
  };

  const handleRecordPayment = async () => {
    if (!selectedParty) {
      Alert.alert('Required', activeTab === 'PAYMENT_IN' ? 'Please select a Customer' : 'Please select a Supplier');
      return;
    }
    if (!amount || parseFloat(amount) <= 0) {
      Alert.alert('Required', 'Please enter a valid amount');
      return;
    }

    setSaving(true);
    try {
      const payload = {
        type: activeTab,
        customerId: activeTab === 'PAYMENT_IN' ? selectedParty.id : null,
        supplierId: activeTab === 'PAYMENT_OUT' ? selectedParty.id : null,
        amount: parseFloat(amount),
        paymentDate: new Date().toISOString().split('T')[0],
        paymentMode,
        referenceNumber,
        notes,
      };

      const res = await api.post('/api/v1/payments', payload);
      if (res.data?.data || res.data?.success) {
        Alert.alert('Success', `${activeTab === 'PAYMENT_IN' ? 'Customer Payment (जमा)' : 'Supplier Payment (निकासी)'} recorded successfully!`);
        setIsModalOpen(false);
        setAmount('');
        setNotes('');
        setReferenceNumber('');
        setSelectedParty(null);
        loadPayments();
      } else {
        Alert.alert('Failed', res.data?.message || 'Could not record payment');
      }
    } catch (e) {
      Alert.alert('Error', e.response?.data?.message || e.message);
    } finally {
      setSaving(false);
    }
  };

  const renderPaymentItem = ({ item }) => {
    const isIncome = item.type === 'PAYMENT_IN';
    return (
      <View style={styles.paymentCard}>
        <View style={styles.cardLeft}>
          <View style={[styles.avatarCircle, { backgroundColor: isIncome ? '#ECFDF5' : '#FEE2E2' }]}>
            <Ionicons
              name={isIncome ? 'arrow-down' : 'arrow-up'}
              size={18}
              color={isIncome ? '#10B981' : '#EF4444'}
            />
          </View>
          <View style={{ marginLeft: 12 }}>
            <Text style={styles.partyName}>{item.partyName || (isIncome ? 'Customer' : 'Supplier')}</Text>
            <Text style={styles.dateMeta}>
              {item.paymentDate} • <Text style={styles.modeHighlight}>{item.paymentMode}</Text>
            </Text>
            {item.referenceNumber ? (
              <Text style={styles.txnNo}>Ref: {item.referenceNumber}</Text>
            ) : null}
          </View>
        </View>
        <View style={{ alignItems: 'flex-end' }}>
          <Text style={[styles.amountText, { color: isIncome ? '#10B981' : '#EF4444' }]}>
            {isIncome ? '+' : '-'} ₹{Number(item.amount || 0).toLocaleString('en-IN')}
          </Text>
          <Text style={[styles.statusBadge, { color: isIncome ? '#10B981' : '#EF4444' }]}>
            {isIncome ? 'जमा (In)' : 'भुगतान (Out)'}
          </Text>
        </View>
      </View>
    );
  };

  const currentPartyList = activeTab === 'PAYMENT_IN' ? customers : suppliers;

  return (
    <SafeAreaView style={styles.container} edges={['top', 'left', 'right']}>
      {/* Top Header with Back Arrow */}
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
        <Text style={styles.headerTitle}>Payments & Transactions</Text>
        <TouchableOpacity
          style={styles.addBtn}
          onPress={() => {
            setSelectedParty(null);
            setIsModalOpen(true);
          }}
          activeOpacity={0.8}
        >
          <Ionicons name="add" size={22} color="#FFFFFF" />
        </TouchableOpacity>
      </View>

      {/* Segmented Tabs: Payment In vs Payment Out */}
      <View style={styles.tabBar}>
        <TouchableOpacity
          style={[styles.tabItem, activeTab === 'PAYMENT_IN' && styles.tabItemActiveIn]}
          onPress={() => setActiveTab('PAYMENT_IN')}
        >
          <Ionicons
            name="arrow-down-circle"
            size={18}
            color={activeTab === 'PAYMENT_IN' ? '#10B981' : '#64748B'}
            style={{ marginRight: 6 }}
          />
          <Text style={[styles.tabText, activeTab === 'PAYMENT_IN' && styles.tabTextActiveIn]}>
            Payment In (जमा)
          </Text>
        </TouchableOpacity>

        <TouchableOpacity
          style={[styles.tabItem, activeTab === 'PAYMENT_OUT' && styles.tabItemActiveOut]}
          onPress={() => setActiveTab('PAYMENT_OUT')}
        >
          <Ionicons
            name="arrow-up-circle"
            size={18}
            color={activeTab === 'PAYMENT_OUT' ? '#EF4444' : '#64748B'}
            style={{ marginRight: 6 }}
          />
          <Text style={[styles.tabText, activeTab === 'PAYMENT_OUT' && styles.tabTextActiveOut]}>
            Payment Out (खर्च)
          </Text>
        </TouchableOpacity>
      </View>

      {/* Payment List */}
      {loading ? (
        <View style={styles.center}>
          <ActivityIndicator size="large" color={Colors.primary} />
          <Text style={{ marginTop: 10, color: Colors.textSecondary }}>Loading Transactions...</Text>
        </View>
      ) : (
        <FlatList
          data={payments}
          keyExtractor={(item, index) => item.id?.toString() || index.toString()}
          renderItem={renderPaymentItem}
          contentContainerStyle={styles.list}
          ListEmptyComponent={
            <View style={styles.emptyContainer}>
              <Ionicons
                name={activeTab === 'PAYMENT_IN' ? 'cash-outline' : 'card-outline'}
                size={48}
                color="#CBD5E1"
              />
              <Text style={styles.emptyTitle}>
                No {activeTab === 'PAYMENT_IN' ? 'Payment In' : 'Payment Out'} Recorded Yet
              </Text>
              <Text style={styles.emptySubtitle}>
                Tap the '+' button at the top to record a new transaction
              </Text>
            </View>
          }
        />
      )}

      {/* Record Payment Modal */}
      <Modal visible={isModalOpen} animationType="slide" transparent={false}>
        <SafeAreaView style={{ flex: 1, backgroundColor: '#FFFFFF' }} edges={['top', 'left', 'right', 'bottom']}>
          <View style={styles.modalHeader}>
            <Text style={styles.modalTitle}>
              {activeTab === 'PAYMENT_IN' ? 'Record Customer Payment In (जमा)' : 'Record Supplier Payment Out (निकासी)'}
            </Text>
            <TouchableOpacity onPress={() => setIsModalOpen(false)} hitSlop={{ top: 10, bottom: 10, left: 10, right: 10 }}>
              <Text style={styles.cancelText}>Cancel</Text>
            </TouchableOpacity>
          </View>

          <ScrollView contentContainerStyle={{ padding: 18, paddingBottom: 40 }} keyboardShouldPersistTaps="handled">
            {/* Select Party */}
            <Text style={styles.label}>
              {activeTab === 'PAYMENT_IN' ? 'Select Customer (Party) *' : 'Select Supplier *'}
            </Text>
            <ScrollView horizontal showsHorizontalScrollIndicator={false} style={{ marginBottom: 14 }}>
              {currentPartyList.length === 0 ? (
                <Text style={{ color: '#94A3B8', fontSize: 13, fontStyle: 'italic', paddingVertical: 8 }}>
                  No {activeTab === 'PAYMENT_IN' ? 'customers' : 'suppliers'} found. Add one in Parties first.
                </Text>
              ) : (
                currentPartyList.map((p) => {
                  const name = p.customerName || p.supplierName || 'Party';
                  const isSelected = selectedParty?.id === p.id;
                  return (
                    <TouchableOpacity
                      key={p.id}
                      style={[
                        styles.partyChip,
                        isSelected && (activeTab === 'PAYMENT_IN' ? styles.partyChipActiveIn : styles.partyChipActiveOut),
                      ]}
                      onPress={() => setSelectedParty(p)}
                    >
                      <Text
                        style={[
                          styles.partyChipText,
                          isSelected && { color: '#FFFFFF', fontWeight: '700' },
                        ]}
                      >
                        {name}
                      </Text>
                    </TouchableOpacity>
                  );
                })
              )}
            </ScrollView>

            {/* Amount */}
            <Text style={styles.label}>Amount (₹) *</Text>
            <TextInput
              style={styles.input}
              placeholder="e.g. 1500"
              placeholderTextColor="#94A3B8"
              keyboardType="numeric"
              value={amount}
              onChangeText={setAmount}
            />

            {/* Payment Mode */}
            <Text style={styles.label}>Payment Mode</Text>
            <View style={styles.modeRow}>
              {['UPI', 'CASH', 'BANK_TRANSFER', 'CHEQUE'].map((m) => (
                <TouchableOpacity
                  key={m}
                  style={[styles.modeChip, paymentMode === m && styles.modeChipActive]}
                  onPress={() => setPaymentMode(m)}
                >
                  <Text style={[styles.modeText, paymentMode === m && { color: '#FFFFFF' }]}>{m}</Text>
                </TouchableOpacity>
              ))}
            </View>

            {/* Reference Number */}
            <Text style={styles.label}>Reference / Transaction ID (Optional)</Text>
            <TextInput
              style={styles.input}
              placeholder="e.g. UPI Ref / Cheque No"
              placeholderTextColor="#94A3B8"
              value={referenceNumber}
              onChangeText={setReferenceNumber}
            />

            {/* Notes */}
            <Text style={styles.label}>Notes / Remarks (Optional)</Text>
            <TextInput
              style={styles.input}
              placeholder="e.g. Cleared bill balance"
              placeholderTextColor="#94A3B8"
              value={notes}
              onChangeText={setNotes}
            />

            {/* Confirm Button */}
            <TouchableOpacity
              style={[
                styles.saveBtn,
                activeTab === 'PAYMENT_OUT' && { backgroundColor: '#EF4444' },
                saving && { opacity: 0.7 },
              ]}
              onPress={handleRecordPayment}
              disabled={saving}
              activeOpacity={0.8}
            >
              {saving ? (
                <ActivityIndicator color="#FFFFFF" />
              ) : (
                <Text style={styles.saveBtnText}>
                  {activeTab === 'PAYMENT_IN' ? 'Confirm & Record Payment In' : 'Confirm & Record Payment Out'}
                </Text>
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
  tabItemActiveIn: {
    backgroundColor: '#ECFDF5',
  },
  tabItemActiveOut: {
    backgroundColor: '#FEF2F2',
  },
  tabText: {
    fontSize: 13,
    fontWeight: '600',
    color: '#64748B',
  },
  tabTextActiveIn: {
    color: '#10B981',
    fontWeight: '700',
  },
  tabTextActiveOut: {
    color: '#EF4444',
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
  paymentCard: {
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
  avatarCircle: {
    width: 40,
    height: 40,
    borderRadius: 20,
    justifyContent: 'center',
    alignItems: 'center',
  },
  partyName: {
    fontSize: 15,
    fontWeight: '700',
    color: '#0F172A',
  },
  dateMeta: {
    fontSize: 12,
    color: '#64748B',
    marginTop: 2,
  },
  modeHighlight: {
    color: '#2563EB',
    fontWeight: '600',
  },
  txnNo: {
    fontSize: 11,
    color: '#94A3B8',
    marginTop: 2,
  },
  amountText: {
    fontSize: 16,
    fontWeight: '800',
  },
  statusBadge: {
    fontSize: 11,
    fontWeight: '700',
    marginTop: 3,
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
  partyChip: {
    paddingHorizontal: 14,
    paddingVertical: 8,
    borderRadius: 20,
    backgroundColor: '#F1F5F9',
    borderWidth: 1,
    borderColor: '#E2E8F0',
    marginRight: 8,
  },
  partyChipActiveIn: {
    backgroundColor: '#10B981',
    borderColor: '#10B981',
  },
  partyChipActiveOut: {
    backgroundColor: '#EF4444',
    borderColor: '#EF4444',
  },
  partyChipText: {
    fontSize: 13,
    color: '#334155',
    fontWeight: '600',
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
  modeRow: {
    flexDirection: 'row',
    flexWrap: 'wrap',
    gap: 8,
    marginBottom: 12,
  },
  modeChip: {
    paddingHorizontal: 12,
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
  modeText: {
    fontSize: 12,
    fontWeight: '700',
    color: '#475569',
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
});
