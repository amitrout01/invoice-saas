import React, { useState, useEffect, useContext } from 'react';
import {
  View,
  Text,
  StyleSheet,
  ScrollView,
  TouchableOpacity,
  RefreshControl,
  Platform,
} from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import { Colors } from '../../constants/theme';
import { AuthContext } from '../../context/AuthContext';
import api from '../../services/api';

export default function DashboardScreen({ navigation }) {
  const { logout, userInfo } = useContext(AuthContext);
  const [metrics, setMetrics] = useState({
    totalSales: 0,
    paidAmount: 0,
    toCollectAmount: 0,
    toPayAmount: 0,
    totalInvoices: 0,
  });
  const [companyName, setCompanyName] = useState('Ambika Marketing');
  const [recentTransactions, setRecentTransactions] = useState([]);
  const [refreshing, setRefreshing] = useState(false);

  useEffect(() => {
    fetchDashboardData();
  }, []);

  const fetchDashboardData = async () => {
    try {
      const [dashRes, compRes, invRes, payRes] = await Promise.all([
        api.get('/api/v1/dashboard').catch(() => null),
        api.get('/api/v1/company').catch(() => null),
        api.get('/api/v1/invoices').catch(() => null),
        api.get('/api/v1/payments').catch(() => null),
      ]);

      if (dashRes?.data?.data) {
        const d = dashRes.data.data;
        setMetrics((prev) => ({
          ...prev,
          totalSales: d.totalRevenue || d.grossRevenue || 0,
          toCollectAmount: d.toCollectAmount != null ? d.toCollectAmount : 0,
          totalInvoices: d.totalInvoices || 0,
        }));
      }

      if (compRes?.data?.data?.companyName) {
        setCompanyName(compRes.data.data.companyName);
      }

      // Combine recent invoices and payments
      const txns = [];
      if (invRes?.data?.data && Array.isArray(invRes.data.data)) {
        invRes.data.data.slice(0, 10).forEach((inv) => {
          txns.push({
            id: 'INV-' + inv.id,
            title: inv.customerName || 'Cash Sale',
            subtitle: `Sales Invoice #${inv.invoiceNumber || ('INV-' + inv.id)}`,
            amount: inv.grandTotal || inv.totalAmount || 0,
            date: inv.invoiceDate || 'Today',
            status: inv.paymentStatus || 'Paid',
            isSale: true,
          });
        });
      }

      if (payRes?.data?.data && Array.isArray(payRes.data.data)) {
        payRes.data.data.slice(0, 10).forEach((p) => {
          txns.push({
            id: 'PAY-' + p.id,
            title: p.partyName || (p.type === 'PAYMENT_IN' ? 'Customer Payment' : 'Supplier Payment'),
            subtitle: p.type === 'PAYMENT_IN' ? 'Payment In (जमा)' : 'Payment Out (खर्च)',
            amount: p.amount || 0,
            date: p.paymentDate || 'Today',
            status: p.paymentMode || 'Completed',
            isSale: false,
            isIncome: p.type === 'PAYMENT_IN',
          });
        });
      }

      // Sort by date / recency
      setRecentTransactions(txns.slice(0, 5));
    } catch (err) {
      console.log('Error fetching dashboard:', err);
    } finally {
      setRefreshing(false);
    }
  };

  const onRefresh = () => {
    setRefreshing(true);
    fetchDashboardData();
  };

  return (
    <SafeAreaView style={styles.container} edges={['top', 'left', 'right']}>
      {/* Top Header Bar with Ambika Crown & Company Edit Shortcut */}
      <View style={styles.headerBar}>
        <View style={styles.headerLeft}>
          <View style={styles.avatarContainer}>
            <Ionicons name="ribbon" size={14} color="#F59E0B" style={styles.crownIcon} />
            <View style={styles.avatarCircle}>
              <Text style={styles.avatarText}>{companyName.charAt(0).toUpperCase()}</Text>
            </View>
          </View>
          <TouchableOpacity
            onPress={() => navigation.navigate('CompanyProfile')}
            activeOpacity={0.7}
            style={styles.nameRow}
          >
            <Text style={styles.storeName} numberOfLines={1}>{companyName}</Text>
            <Ionicons name="chevron-forward" size={16} color="#64748B" style={{ marginLeft: 2 }} />
          </TouchableOpacity>
        </View>

        <View style={styles.headerRight}>
          <TouchableOpacity
            style={styles.profileEditBtn}
            onPress={() => navigation.navigate('CompanyProfile')}
            activeOpacity={0.7}
          >
            <Ionicons name="business-outline" size={20} color="#1E293B" />
          </TouchableOpacity>
          <TouchableOpacity
            style={styles.logoutBtn}
            onPress={logout}
            activeOpacity={0.7}
          >
            <Ionicons name="log-out-outline" size={20} color="#EF4444" />
          </TouchableOpacity>
        </View>
      </View>

      <ScrollView
        contentContainerStyle={styles.scroll}
        refreshControl={<RefreshControl refreshing={refreshing} onRefresh={onRefresh} />}
        showsVerticalScrollIndicator={false}
      >
        {/* Upgrade / Annual Plan Banner */}
        <View style={styles.bannerCard}>
          <View style={{ flex: 1 }}>
            <Text style={styles.bannerTitle}>Save up to 65%</Text>
            <Text style={styles.bannerSubtitle}>Upgrade to Annual Plan</Text>
            <TouchableOpacity style={styles.talkToSalesBtn} activeOpacity={0.8}>
              <Text style={styles.talkToSalesText}>Talk to Sales ➔</Text>
            </TouchableOpacity>
          </View>
          <View style={styles.bannerIconBox}>
            <Ionicons name="laptop-outline" size={54} color="#94A3B8" />
          </View>
        </View>

        {/* To Collect & To Pay Cards */}
        <View style={styles.collectPayRow}>
          <TouchableOpacity
            style={[styles.collectPayCard, { backgroundColor: '#F0FDF4', borderColor: '#BBF7D0' }]}
            onPress={() => navigation.navigate('Main', { screen: 'PartiesTab' })}
            activeOpacity={0.8}
          >
            <View style={styles.collectHeader}>
              <Text style={styles.collectValue}>₹{metrics.toCollectAmount.toLocaleString('en-IN')}</Text>
              <Ionicons name="chevron-forward" size={16} color="#16A34A" />
            </View>
            <View style={styles.arrowLabelRow}>
              <Text style={[styles.collectLabel, { color: '#16A34A' }]}>To Collect</Text>
              <Ionicons name="arrow-down" size={14} color="#16A34A" style={{ marginLeft: 4 }} />
            </View>
          </TouchableOpacity>

          <TouchableOpacity
            style={[styles.collectPayCard, { backgroundColor: '#FEF2F2', borderColor: '#FECACA' }]}
            onPress={() => navigation.navigate('Payments', { initialType: 'PAYMENT_OUT' })}
            activeOpacity={0.8}
          >
            <View style={styles.collectHeader}>
              <Text style={styles.payValue}>₹{metrics.toPayAmount.toLocaleString('en-IN')}</Text>
              <Ionicons name="chevron-forward" size={16} color="#DC2626" />
            </View>
            <View style={styles.arrowLabelRow}>
              <Text style={[styles.collectLabel, { color: '#DC2626' }]}>To Pay</Text>
              <Ionicons name="arrow-up" size={14} color="#DC2626" style={{ marginLeft: 4 }} />
            </View>
          </TouchableOpacity>
        </View>

        <TouchableOpacity
          style={styles.moreExpandBtn}
          onPress={() => navigation.navigate('CompanyProfile')}
        >
          <Text style={styles.moreExpandText}>More ↓</Text>
        </TouchableOpacity>

        {/* Recent Transactions Section */}
        <View style={styles.recentHeaderRow}>
          <Text style={styles.recentTitle}>Recent Transactions</Text>
          <TouchableOpacity onPress={() => navigation.navigate('Main', { screen: 'PaymentsTab' })}>
            <Text style={styles.viewAllText}>VIEW ALL ➔</Text>
          </TouchableOpacity>
        </View>

        {recentTransactions.length === 0 ? (
          <View style={styles.emptyCard}>
            <Ionicons name="receipt-outline" size={36} color="#CBD5E1" />
            <Text style={styles.emptyCardText}>No recent transactions found</Text>
          </View>
        ) : (
          recentTransactions.map((t) => (
            <View key={t.id} style={styles.transactionCard}>
              <View style={{ flex: 1 }}>
                <Text style={styles.txnTitle}>{t.title}</Text>
                <Text style={styles.txnSub}>{t.subtitle}</Text>
                <Text style={styles.txnDate}>{t.date}</Text>
              </View>
              <View style={{ alignItems: 'flex-end' }}>
                <Text style={styles.txnAmount}>₹{Number(t.amount).toLocaleString('en-IN')}</Text>
                <View style={styles.paidBadge}>
                  <Text style={styles.paidBadgeText}>{t.status}</Text>
                </View>
              </View>
            </View>
          ))
        )}

        <View style={{ height: 100 }} />
      </ScrollView>

      {/* Floating Bottom Quick Action Buttons */}
      <View style={styles.bottomFloatingContainer}>
        <TouchableOpacity
          style={styles.receivedPaymentBtn}
          onPress={() => navigation.navigate('Payments', { initialType: 'PAYMENT_IN' })}
          activeOpacity={0.85}
        >
          <Text style={styles.receivedPaymentText}>Received Payment</Text>
        </TouchableOpacity>

        <TouchableOpacity
          style={styles.centerFabBtn}
          onPress={() => navigation.navigate('CreateInvoice')}
          activeOpacity={0.85}
        >
          <Ionicons name="add" size={28} color="#FFFFFF" />
        </TouchableOpacity>

        <TouchableOpacity
          style={styles.billInvoiceBtn}
          onPress={() => navigation.navigate('CreateInvoice')}
          activeOpacity={0.85}
        >
          <Text style={styles.billInvoiceText}>+ Bill / Invoice</Text>
        </TouchableOpacity>
      </View>
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  container: {
    flex: 1,
    backgroundColor: '#FFFFFF',
  },
  headerBar: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    paddingHorizontal: 16,
    paddingVertical: 12,
    backgroundColor: '#FFFFFF',
    borderBottomWidth: 1,
    borderBottomColor: '#F1F5F9',
  },
  headerLeft: {
    flexDirection: 'row',
    alignItems: 'center',
    flex: 1,
  },
  avatarContainer: {
    position: 'relative',
    marginRight: 10,
  },
  crownIcon: {
    position: 'absolute',
    top: -8,
    left: 12,
    zIndex: 1,
  },
  avatarCircle: {
    width: 38,
    height: 38,
    borderRadius: 19,
    backgroundColor: '#38BDF8',
    justifyContent: 'center',
    alignItems: 'center',
  },
  avatarText: {
    color: '#FFFFFF',
    fontSize: 18,
    fontWeight: '800',
  },
  nameRow: {
    flexDirection: 'row',
    alignItems: 'center',
    flex: 1,
  },
  storeName: {
    fontSize: 18,
    fontWeight: '800',
    color: '#1E293B',
  },
  headerRight: {
    flexDirection: 'row',
    alignItems: 'center',
    gap: 8,
  },
  profileEditBtn: {
    padding: 8,
    borderRadius: 8,
    backgroundColor: '#F1F5F9',
  },
  logoutBtn: {
    padding: 8,
    borderRadius: 8,
    backgroundColor: '#FEF2F2',
  },
  scroll: {
    paddingHorizontal: 16,
    paddingTop: 12,
  },
  bannerCard: {
    flexDirection: 'row',
    backgroundColor: '#F7F3EE',
    borderRadius: 16,
    padding: 16,
    alignItems: 'center',
    marginBottom: 16,
    borderWidth: 1,
    borderColor: '#EFE8DE',
  },
  bannerTitle: {
    fontSize: 16,
    fontWeight: '800',
    color: '#1E293B',
  },
  bannerSubtitle: {
    fontSize: 12,
    color: '#64748B',
    marginTop: 2,
    marginBottom: 10,
  },
  talkToSalesBtn: {
    backgroundColor: '#FFFFFF',
    paddingHorizontal: 12,
    paddingVertical: 6,
    borderRadius: 8,
    alignSelf: 'flex-start',
    borderWidth: 1,
    borderColor: '#E2E8F0',
  },
  talkToSalesText: {
    fontSize: 12,
    fontWeight: '700',
    color: '#334155',
  },
  bannerIconBox: {
    paddingLeft: 8,
  },
  collectPayRow: {
    flexDirection: 'row',
    gap: 12,
    marginBottom: 6,
  },
  collectPayCard: {
    flex: 1,
    borderRadius: 14,
    padding: 14,
    borderWidth: 1,
  },
  collectHeader: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
  },
  collectValue: {
    fontSize: 20,
    fontWeight: '800',
    color: '#1E293B',
  },
  payValue: {
    fontSize: 20,
    fontWeight: '800',
    color: '#1E293B',
  },
  arrowLabelRow: {
    flexDirection: 'row',
    alignItems: 'center',
    marginTop: 8,
  },
  collectLabel: {
    fontSize: 13,
    fontWeight: '700',
  },
  moreExpandBtn: {
    alignSelf: 'center',
    paddingVertical: 6,
    paddingHorizontal: 12,
    marginBottom: 12,
  },
  moreExpandText: {
    fontSize: 13,
    fontWeight: '700',
    color: '#475569',
  },
  recentHeaderRow: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    alignItems: 'center',
    marginVertical: 10,
  },
  recentTitle: {
    fontSize: 15,
    fontWeight: '800',
    color: '#1E293B',
  },
  viewAllText: {
    fontSize: 12,
    fontWeight: '800',
    color: '#4F46E5',
  },
  emptyCard: {
    backgroundColor: '#F8FAFC',
    borderRadius: 12,
    padding: 24,
    alignItems: 'center',
    borderWidth: 1,
    borderColor: '#E2E8F0',
  },
  emptyCardText: {
    fontSize: 13,
    color: '#94A3B8',
    marginTop: 8,
  },
  transactionCard: {
    flexDirection: 'row',
    justifyContent: 'space-between',
    backgroundColor: '#FFFFFF',
    borderRadius: 14,
    padding: 16,
    marginBottom: 10,
    borderWidth: 1,
    borderColor: '#E2E8F0',
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 1 },
    shadowOpacity: 0.04,
    shadowRadius: 3,
    elevation: 1,
  },
  txnTitle: {
    fontSize: 15,
    fontWeight: '800',
    color: '#0F172A',
  },
  txnSub: {
    fontSize: 12,
    color: '#64748B',
    marginTop: 3,
  },
  txnDate: {
    fontSize: 11,
    color: '#94A3B8',
    marginTop: 4,
  },
  txnAmount: {
    fontSize: 16,
    fontWeight: '800',
    color: '#0F172A',
  },
  paidBadge: {
    backgroundColor: '#F0FDF4',
    paddingHorizontal: 8,
    paddingVertical: 3,
    borderRadius: 6,
    marginTop: 6,
    borderWidth: 1,
    borderColor: '#DCFCE7',
  },
  paidBadgeText: {
    fontSize: 11,
    fontWeight: '700',
    color: '#16A34A',
  },
  bottomFloatingContainer: {
    position: 'absolute',
    bottom: 16,
    left: 16,
    right: 16,
    flexDirection: 'row',
    alignItems: 'center',
    justifyContent: 'space-between',
  },
  receivedPaymentBtn: {
    flex: 1,
    backgroundColor: '#1E293B',
    paddingVertical: 14,
    borderRadius: 28,
    alignItems: 'center',
    justifyContent: 'center',
    marginRight: 8,
    shadowColor: '#000',
    shadowOffset: { width: 0, height: 3 },
    shadowOpacity: 0.2,
    shadowRadius: 5,
    elevation: 4,
  },
  receivedPaymentText: {
    color: '#FFFFFF',
    fontSize: 13,
    fontWeight: '700',
  },
  centerFabBtn: {
    width: 48,
    height: 48,
    borderRadius: 24,
    backgroundColor: '#34D399',
    justifyContent: 'center',
    alignItems: 'center',
    shadowColor: '#34D399',
    shadowOffset: { width: 0, height: 3 },
    shadowOpacity: 0.35,
    shadowRadius: 5,
    elevation: 5,
  },
  billInvoiceBtn: {
    flex: 1,
    backgroundColor: '#4F46E5',
    paddingVertical: 14,
    borderRadius: 28,
    alignItems: 'center',
    justifyContent: 'center',
    marginLeft: 8,
    shadowColor: '#4F46E5',
    shadowOffset: { width: 0, height: 3 },
    shadowOpacity: 0.25,
    shadowRadius: 5,
    elevation: 4,
  },
  billInvoiceText: {
    color: '#FFFFFF',
    fontSize: 13,
    fontWeight: '700',
  },
});
