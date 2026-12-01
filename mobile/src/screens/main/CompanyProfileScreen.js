import React, { useState, useEffect } from 'react';
import {
  View,
  Text,
  StyleSheet,
  TextInput,
  TouchableOpacity,
  ScrollView,
  Alert,
  ActivityIndicator,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { Colors } from '../../constants/theme';
import api from '../../services/api';

export default function CompanyProfileScreen({ navigation }) {
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);

  // Form Fields
  const [companyName, setCompanyName] = useState('');
  const [mobileNumber, setMobileNumber] = useState('');
  const [panNumber, setPanNumber] = useState('');
  const [city, setCity] = useState('');
  const [state, setState] = useState('');
  const [gstNumber, setGstNumber] = useState('');
  const [address, setAddress] = useState('');
  const [accountNo, setAccountNo] = useState('');
  const [ifsc, setIfsc] = useState('');
  const [bankName, setBankName] = useState('');
  const [upiId, setUpiId] = useState('');

  useEffect(() => {
    loadCompanyDetails();
  }, []);

  const loadCompanyDetails = async () => {
    setLoading(true);
    try {
      const res = await api.get('/api/v1/company');
      if (res.data?.data) {
        const c = res.data.data;
        setCompanyName(c.companyName || '');
        setMobileNumber(c.mobileNumber || '');
        setPanNumber(c.panNumber || '');
        setCity(c.city || '');
        setState(c.state || '');
        setGstNumber(c.gstNumber || '');
        setAddress(c.address || '');
        setAccountNo(c.accountNo || '');
        setIfsc(c.ifsc || '');
        setBankName(c.bankName || '');
        setUpiId(c.upiId || '');
      }
    } catch (e) {
      console.log('Error loading company details:', e);
    } finally {
      setLoading(false);
    }
  };

  const handleSaveCompany = async () => {
    if (!companyName.trim()) {
      Alert.alert('Required', 'Company / Business Name is required');
      return;
    }
    if (!mobileNumber.trim()) {
      Alert.alert('Required', 'Mobile number is required');
      return;
    }
    if (!panNumber.trim()) {
      Alert.alert('Required', 'PAN Number is required');
      return;
    }
    if (!address.trim()) {
      Alert.alert('Required', 'Business Address is required');
      return;
    }
    if (!accountNo.trim()) {
      Alert.alert('Required', 'Bank Account Number is required');
      return;
    }

    setSaving(true);
    try {
      const payload = {
        companyName,
        mobileNumber,
        panNumber,
        city,
        state,
        gstNumber,
        address,
        accountNo,
        ifsc,
        bankName,
        upiId,
      };

      const res = await api.post('/api/v1/company', payload);
      if (res.data?.success) {
        Alert.alert('Success', 'Business details updated successfully!', [
          { text: 'OK', onPress: () => navigation.goBack() },
        ]);
      } else {
        Alert.alert('Error', res.data?.message || 'Failed to update details');
      }
    } catch (e) {
      Alert.alert('Error', e.response?.data?.message || e.message);
    } finally {
      setSaving(false);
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
        <Text style={styles.headerTitle}>Business Profile & Settings</Text>
        <View style={{ width: 36 }} />
      </View>

      {loading ? (
        <View style={styles.centerContainer}>
          <ActivityIndicator size="large" color={Colors.primary} />
          <Text style={{ marginTop: 12, color: Colors.textSecondary }}>Loading Business Details...</Text>
        </View>
      ) : (
        <ScrollView
          contentContainerStyle={styles.scroll}
          showsVerticalScrollIndicator={false}
          keyboardShouldPersistTaps="handled"
        >
          {/* Business Info Section */}
          <Text style={styles.sectionHeader}>Business Information</Text>

          <Text style={styles.label}>Company / Shop Name *</Text>
          <TextInput
            style={styles.input}
            placeholder="e.g. Ambika Marketing"
            placeholderTextColor="#94A3B8"
            value={companyName}
            onChangeText={setCompanyName}
          />

          <View style={styles.row}>
            <View style={{ flex: 1, marginRight: 8 }}>
              <Text style={styles.label}>Mobile Number *</Text>
              <TextInput
                style={styles.input}
                placeholder="e.g. 9876543210"
                placeholderTextColor="#94A3B8"
                keyboardType="phone-pad"
                value={mobileNumber}
                onChangeText={setMobileNumber}
              />
            </View>
            <View style={{ flex: 1, marginLeft: 8 }}>
              <Text style={styles.label}>PAN Number *</Text>
              <TextInput
                style={styles.input}
                placeholder="e.g. ABCDE1234F"
                placeholderTextColor="#94A3B8"
                autoCapitalize="characters"
                value={panNumber}
                onChangeText={setPanNumber}
              />
            </View>
          </View>

          <Text style={styles.label}>GSTIN (Optional)</Text>
          <TextInput
            style={styles.input}
            placeholder="e.g. 21ABCDE1234F1Z5"
            placeholderTextColor="#94A3B8"
            autoCapitalize="characters"
            value={gstNumber}
            onChangeText={setGstNumber}
          />

          <Text style={styles.label}>Business Address *</Text>
          <TextInput
            style={[styles.input, { height: 70, textAlignVertical: 'top', paddingTop: 10 }]}
            placeholder="Complete street address / market"
            placeholderTextColor="#94A3B8"
            multiline
            numberOfLines={3}
            value={address}
            onChangeText={setAddress}
          />

          <View style={styles.row}>
            <View style={{ flex: 1, marginRight: 8 }}>
              <Text style={styles.label}>City</Text>
              <TextInput
                style={styles.input}
                placeholder="e.g. Baripada"
                placeholderTextColor="#94A3B8"
                value={city}
                onChangeText={setCity}
              />
            </View>
            <View style={{ flex: 1, marginLeft: 8 }}>
              <Text style={styles.label}>State</Text>
              <TextInput
                style={styles.input}
                placeholder="e.g. Odisha"
                placeholderTextColor="#94A3B8"
                value={state}
                onChangeText={setState}
              />
            </View>
          </View>

          {/* Bank & Payment Information */}
          <Text style={[styles.sectionHeader, { marginTop: 22 }]}>Bank & UPI Settlement Details</Text>

          <Text style={styles.label}>Bank Name</Text>
          <TextInput
            style={styles.input}
            placeholder="e.g. State Bank of India"
            placeholderTextColor="#94A3B8"
            value={bankName}
            onChangeText={setBankName}
          />

          <View style={styles.row}>
            <View style={{ flex: 1.2, marginRight: 8 }}>
              <Text style={styles.label}>Account Number *</Text>
              <TextInput
                style={styles.input}
                placeholder="e.g. 12345678901"
                placeholderTextColor="#94A3B8"
                keyboardType="numeric"
                value={accountNo}
                onChangeText={setAccountNo}
              />
            </View>
            <View style={{ flex: 0.8, marginLeft: 8 }}>
              <Text style={styles.label}>IFSC Code</Text>
              <TextInput
                style={styles.input}
                placeholder="e.g. SBIN0001234"
                placeholderTextColor="#94A3B8"
                autoCapitalize="characters"
                value={ifsc}
                onChangeText={setIfsc}
              />
            </View>
          </View>

          <Text style={styles.label}>UPI ID / VPA (for QR payments)</Text>
          <TextInput
            style={styles.input}
            placeholder="e.g. business@okaxis"
            placeholderTextColor="#94A3B8"
            autoCapitalize="none"
            value={upiId}
            onChangeText={setUpiId}
          />

          {/* Submit Button */}
          <TouchableOpacity
            style={[styles.saveBtn, saving && { opacity: 0.7 }]}
            onPress={handleSaveCompany}
            disabled={saving}
            activeOpacity={0.8}
          >
            {saving ? (
              <ActivityIndicator color="#FFFFFF" />
            ) : (
              <>
                <Ionicons name="checkmark-circle-outline" size={20} color="#FFFFFF" style={{ marginRight: 8 }} />
                <Text style={styles.saveBtnText}>Save Business Settings</Text>
              </>
            )}
          </TouchableOpacity>
        </ScrollView>
      )}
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
    paddingVertical: 14,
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
  centerContainer: {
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
    marginBottom: 12,
  },
  label: {
    fontSize: 13,
    fontWeight: '600',
    color: '#334155',
    marginBottom: 6,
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
    marginBottom: 10,
  },
  row: {
    flexDirection: 'row',
    justifyContent: 'space-between',
  },
  saveBtn: {
    flexDirection: 'row',
    backgroundColor: '#2563EB',
    height: 52,
    borderRadius: 12,
    justifyContent: 'center',
    alignItems: 'center',
    marginTop: 24,
    shadowColor: '#2563EB',
    shadowOffset: { width: 0, height: 3 },
    shadowOpacity: 0.25,
    shadowRadius: 6,
    elevation: 3,
  },
  saveBtnText: {
    color: '#FFFFFF',
    fontSize: 16,
    fontWeight: '700',
  },
});
