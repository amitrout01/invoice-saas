import React, { useState } from 'react';
import {
  View,
  Text,
  TextInput,
  TouchableOpacity,
  StyleSheet,
  ActivityIndicator,
  Alert,
  ScrollView,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Colors } from '../../constants/theme';
import api from '../../services/api';

export default function SignupScreen({ navigation }) {
  const [fullName, setFullName] = useState('');
  const [mobileNumber, setMobileNumber] = useState('');
  const [password, setPassword] = useState('');
  const [otp, setOtp] = useState('');
  const [isOtpSent, setIsOtpSent] = useState(false);
  const [loading, setLoading] = useState(false);

  const handleSendOtp = async () => {
    if (!mobileNumber || mobileNumber.length < 10) {
      Alert.alert('Invalid Number', 'Please enter a valid 10-digit mobile number');
      return;
    }
    setLoading(true);
    try {
      const res = await api.post('/auth/api/send-otp', { mobileNumber });
      if (res.data && res.data.success === 'true') {
        setIsOtpSent(true);
        Alert.alert('OTP Sent', `Verification code sent to +91 ${mobileNumber}`);
      } else {
        Alert.alert('Error', res.data.message || 'Failed to send OTP');
      }
    } catch (err) {
      Alert.alert('Error', err.response?.data?.message || 'Could not send OTP');
    } finally {
      setLoading(false);
    }
  };

  const handleRegister = async () => {
    if (!fullName || !mobileNumber || !password || !otp) {
      Alert.alert('Missing Fields', 'Please complete all details including the received OTP');
      return;
    }
    setLoading(true);
    try {
      const res = await api.post('/auth/api/signup', {
        fullName,
        mobileNumber,
        password,
        otp,
      });

      if (res.data && res.data.success === 'true') {
        Alert.alert(
          'Registration Successful! 🎉',
          'Your 14-day free trial has been activated. Please login.',
          [{ text: 'Proceed to Login', onPress: () => navigation.navigate('Login') }]
        );
      } else {
        Alert.alert('Signup Failed', res.data.message || 'Error creating account');
      }
    } catch (err) {
      Alert.alert('Signup Error', err.response?.data?.message || 'Invalid details or expired OTP');
    } finally {
      setLoading(false);
    }
  };

  return (
    <SafeAreaView style={styles.container}>
      <ScrollView contentContainerStyle={styles.scroll}>
        <View style={styles.header}>
          <Text style={styles.title}>Register Your Business</Text>
          <Text style={styles.subtitle}>
            Start fast GST billing & automatic khata ledger in seconds
          </Text>
        </View>

        <View style={styles.card}>
          <Text style={styles.label}>Your Name / Business Owner</Text>
          <TextInput
            style={styles.input}
            placeholder="e.g. Amit Kumar"
            value={fullName}
            onChangeText={setFullName}
          />

          <Text style={styles.label}>Mobile Number (For Login & OTP)</Text>
          <View style={styles.mobileRow}>
            <Text style={styles.prefix}>+91</Text>
            <TextInput
              style={styles.mobileInput}
              placeholder="9876543210"
              keyboardType="phone-pad"
              maxLength={10}
              value={mobileNumber}
              onChangeText={setMobileNumber}
              editable={!isOtpSent}
            />
            {!isOtpSent && (
              <TouchableOpacity style={styles.otpBtn} onPress={handleSendOtp} disabled={loading}>
                <Text style={styles.otpBtnText}>Send OTP</Text>
              </TouchableOpacity>
            )}
          </View>

          {isOtpSent && (
            <View style={{ marginTop: 14 }}>
              <Text style={styles.label}>Enter 6-Digit Verification OTP</Text>
              <TextInput
                style={styles.input}
                placeholder="Enter SMS OTP"
                keyboardType="numeric"
                maxLength={6}
                value={otp}
                onChangeText={setOtp}
              />
            </View>
          )}

          <Text style={[styles.label, { marginTop: 14 }]}>Create Secure Password</Text>
          <TextInput
            style={styles.input}
            placeholder="••••••••"
            secureTextEntry
            value={password}
            onChangeText={setPassword}
          />

          <TouchableOpacity
            style={[styles.submitBtn, loading && { opacity: 0.7 }]}
            onPress={handleRegister}
            disabled={loading}
          >
            {loading ? (
              <ActivityIndicator color={Colors.white} />
            ) : (
              <Text style={styles.submitBtnText}>Create Account & Start Trial</Text>
            )}
          </TouchableOpacity>
        </View>

        <TouchableOpacity onPress={() => navigation.navigate('Login')} style={styles.loginBack}>
          <Text style={styles.loginBackText}>Already have an account? <Text style={{ color: Colors.primary, fontWeight: '700' }}>Login</Text></Text>
        </TouchableOpacity>
      </ScrollView>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: Colors.background },
  scroll: { padding: 24, justifyContent: 'center' },
  header: { marginBottom: 24, alignItems: 'center' },
  title: { fontSize: 24, fontWeight: '800', color: Colors.text },
  subtitle: { fontSize: 13, color: Colors.textSecondary, marginTop: 4, textAlign: 'center' },
  card: {
    backgroundColor: Colors.card,
    borderRadius: 16,
    padding: 20,
    borderWidth: 1,
    borderColor: Colors.border,
    elevation: 2,
  },
  label: { fontSize: 13, fontWeight: '600', color: Colors.text, marginBottom: 6 },
  input: {
    backgroundColor: Colors.inputBg,
    borderWidth: 1,
    borderColor: Colors.border,
    borderRadius: 10,
    height: 48,
    paddingHorizontal: 14,
    fontSize: 15,
    color: Colors.text,
  },
  mobileRow: {
    flexDirection: 'row',
    alignItems: 'center',
    backgroundColor: Colors.inputBg,
    borderWidth: 1,
    borderColor: Colors.border,
    borderRadius: 10,
    paddingHorizontal: 12,
    height: 48,
  },
  prefix: { fontSize: 15, fontWeight: '600', color: Colors.text, marginRight: 6 },
  mobileInput: { flex: 1, fontSize: 15, color: Colors.text, fontWeight: '600' },
  otpBtn: {
    backgroundColor: Colors.primary,
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 6,
  },
  otpBtnText: { color: Colors.white, fontSize: 12, fontWeight: '700' },
  submitBtn: {
    backgroundColor: Colors.primary,
    height: 50,
    borderRadius: 12,
    justifyContent: 'center',
    alignItems: 'center',
    marginTop: 22,
  },
  submitBtnText: { color: Colors.white, fontSize: 15, fontWeight: '700' },
  loginBack: { alignSelf: 'center', marginTop: 20 },
  loginBackText: { fontSize: 14, color: Colors.textSecondary },
});
