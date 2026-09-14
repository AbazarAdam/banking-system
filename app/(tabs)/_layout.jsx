import { Tabs, Redirect } from 'expo-router';
import { MaterialCommunityIcons } from '@expo/vector-icons';
import { useAuth } from '../../context/AuthContext';
import { colors } from '../../constants/theme';
export default function TabsLayout() {
  const { token, loading, role } = useAuth();
  if (loading) return null;
  if (!token || role !== 'USER') return <Redirect href="/login" />;
  return <Tabs screenOptions={{
    headerShown: false,
    tabBarActiveTintColor: colors.blue,
    tabBarInactiveTintColor: colors.muted,
    tabBarLabelStyle: { fontSize: 11, fontWeight: '600' },
    tabBarStyle: { height: 68, paddingBottom: 8, paddingTop: 6 },
    tabBarIcon: ({ color, size, focused }) => <MaterialCommunityIcons name="circle" color={focused ? color : 'transparent'} size={size} />,
  }}>
    <Tabs.Screen name="dashboard" options={{ title: 'Home', tabBarIcon: ({ color, size }) => <MaterialCommunityIcons name="view-dashboard-outline" color={color} size={size} /> }} />
    <Tabs.Screen name="accounts" options={{ title: 'Accounts', tabBarIcon: ({ color, size }) => <MaterialCommunityIcons name="credit-card-outline" color={color} size={size} /> }} />
    <Tabs.Screen name="transfer" options={{ title: 'Transfer', tabBarIcon: ({ color, size }) => <MaterialCommunityIcons name="swap-horizontal" color={color} size={size} /> }} />
    <Tabs.Screen name="transactions" options={{ title: 'Activity', tabBarIcon: ({ color, size }) => <MaterialCommunityIcons name="history" color={color} size={size} /> }} />
    <Tabs.Screen name="profile" options={{ title: 'Profile', tabBarIcon: ({ color, size }) => <MaterialCommunityIcons name="account-outline" color={color} size={size} /> }} />
  </Tabs>;
}