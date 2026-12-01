import React, { useState, useContext } from 'react';
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  StyleSheet,
  ActivityIndicator,
  Alert,
  KeyboardAvoidingView,
  Platform,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Colors } from '../../constants/theme';
import { AuthContext } from '../../context/AuthContext';
import api from '../../services/api';

export default function LoginScreen({ navigation }) {
  const [mobileNumber, setMobileNumber] = useState('');
  const [otp, setOtp] = useState('');
  const [isOtpSent, setIsOtpSent] = useState(false);
  const [loading, setLoading] = useState(false);
  const { loginWithToken } = useContext(AuthContext);

  const handleSendOtp = async () => {
    if (!mobileNumber || mobileNumber.length < 10) {
      Alert.alert('Invalid Number', 'Please enter a valid 10-digit mobile number');
      return;
    }
    setLoading(true);
    try {
      const res = await api.post('/auth/api/mobile-login', { mobileNumber });
      if (res.data && res.data.success === 'true') {
        setIsOtpSent(true);
        Alert.alert('OTP Sent', `Verification code sent to +91 ${mobileNumber}`);
      } else {
        Alert.alert('Error', res.data.message || 'Failed to send OTP');
      }
    } catch (err) {
      const msg = err.response?.data?.message || 'Mobile number not found. Please register first.';
      Alert.alert('Login Notice', msg);
    } finally {
      setLoading(false);
    }
  };

  const handleVerifyOtp = async () => {
    if (!otp || otp.length < 4) {
      Alert.alert('Invalid OTP', 'Please enter the 6-digit OTP code');
      return;
    }
    setLoading(true);
    try {
      const res = await api.post('/auth/api/verify-login-otp', { mobileNumber, otp });
      if (res.data && res.data.success === 'true' && res.data.data?.accessToken) {
        await loginWithToken(res.data.data.accessToken, mobileNumber);
      } else {
        Alert.alert('Verification Failed', res.data.message || 'Invalid OTP');
      }
    } catch (err) {
      const msg = err.response?.data?.message || 'Invalid or expired OTP';
      Alert.alert('Error', msg);
    } finally {
      setLoading(false);
    }
  };

  return (
    <SafeAreaView style={styles.container}>
      <KeyboardAvoidingView
        behavior={Platform.OS === 'ios' ? 'padding' : 'height'}
        style={styles.innerContainer}
      >
        <View style={styles.header}>
          <View style={styles.badge}>
            <Text style={styles.badgeText}>myBillBook Inspired</Text>
          </View>
          <Text style={styles.title}>Welcome to Invoice SaaS</Text>
          <Text style={styles.subtitle}>
            Enter your mobile number to manage invoices, payments & stock instantly
          </Text>
        </View>

        <View style={styles.formCard}>
          <Text style={styles.inputLabel}>Mobile Number</Text>
          <View style={styles.inputRow}>
            <Text style={styles.countryCode}>🇮🇳 +91</Text>
            <TextInput
              style={styles.mobileInput}
              placeholder="98765 43210"
              keyboardType="phone-pad"
              maxLength={10}
              value={mobileNumber}
              onChangeText={setMobileNumber}
              editable={!isOtpSent}
            />
          </View>

          {isOtpSent && (
            <View style={{ marginTop: 20 }}>
              <Text style={styles.inputLabel}>Enter 6-Digit OTP</Text>
              <TextInput
                style={styles.otpInput}
                placeholder="• • • • • •"
                keyboardType="numeric"
                maxLength={6}
                value={otp}
                onChangeText={setOtp}
              />
              <TouchableOpacity onPress={() => setIsOtpSent(false)} style={styles.changeNumberBtn}>
                <Text style={styles.changeNumberText}>Edit Phone Number</Text>
              </TouchableOpacity>
            </View>
          )}

          <TouchableOpacity
            style={[styles.primaryBtn, loading && { opacity: 0.7 }]}
            onPress={isOtpSent ? handleVerifyOtp : handleSendOtp}
            disabled={loading}
          >
            {loading ? (
              <ActivityIndicator color={Colors.white} />
            ) : (
              <Text style={styles.primaryBtnText}>
                {isOtpSent ? 'Verify OTP & Login' : 'Get OTP on Phone'}
              </Text>
            )}
          </TouchableOpacity>
        </View>

        <View style={styles.footer}>
          <Text style={styles.footerText}>New dukandar / business owner?</Text>
          <TouchableOpacity onPress={() => navigation.navigate('Signup')}>
            <Text style={styles.signupLink}> Register with Free 14-Day Trial</Text>
          </TouchableOpacity>
        </View>
      </KeyboardAvoidingView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.background },
  innerContainer: { flex: 1, padding: 24, justifyContent: 'center' },
  header: { marginBottom: 28, alignItems: 'center' },
  badge: {
    backgroundColor: Colors.primaryLight,
    paddingHorizontal: 12,
    paddingVertical: 4,
    borderRadius: 20,
    marginBottom: 10,
  },
  badgeText: { color: Colors.primary, fontSize: 12, fontWeight: '700' },
  title: { fontSize: 24, fontWeight: '800', color: Colors.text, textAlign: 'center' },
  subtitle: {
    fontSize: 14,
    color: Colors.textSecondary,
    textAlign: 'center',
    marginTop: 6,
    paddingHorizontal: 10,
  },
  formCard: {
    backgroundColor: Colors.card,
    borderRadius: 16,
    padding: 20,
    shadowColor: '#000',
    shadowOpacity: 0.05,
    shadowRadius: 10,
    elevation: 2,
    borderWidth: 1,
    borderColor: Colors.border,
  },
  inputLabel: { fontSize: 13, fontWeight: '600', color: Colors.text, marginBottom: 8 },
  inputRow: {
    flexDirection: 'row',
    alignItems: 'center',
    borderWidth: 1,
    borderColor: Colors.border,
    borderRadius: 12,
    backgroundColor: Colors.inputBg,
    paddingHorizontal: 12,
    height: 52,
  },
  countryCode: { fontSize: 15, fontWeight: '600', color: Colors.text, marginRight: 8 },
  mobileInput: { flex: 1, fontSize: 16, color: Colors.text, fontWeight: '600' },
  otpInput: {
    borderWidth: 1,
    borderColor: Colors.border,
    borderRadius: 12,
    backgroundColor: Colors.inputBg,
    height: 52,
    fontSize: 20,
    textAlign: 'center',
    letterSpacing: 8,
    fontWeight: '700',
    color: Colors.text,
  },
  changeNumberBtn: { marginTop: 8, alignSelf: 'flex-end' },
  changeNumberText: { fontSize: 12, color: Colors.primary, fontWeight: '600' },
  primaryBtn: {
    backgroundColor: Colors.primary,
    height: 52,
    borderRadius: 12,
    justifyContent: 'center',
    alignItems: 'center',
    marginTop: 24,
  },
  primaryBtnText: { color: Colors.white, fontSize: 16, fontWeight: '700' },
  footer: { flexDirection: 'row', justifyContent: 'center', marginTop: 24, alignItems: 'center' },
  footerText: { fontSize: 13, color: Colors.textSecondary },
  signupLink: { fontSize: 13, color: Colors.primary, fontWeight: '700' },
});
