import { RefreshControl, ScrollView, StyleSheet, View } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { colors } from '../constants/theme';

export default function Screen({ children, refreshing = false, onRefresh, contentContainerStyle }) {
  return <SafeAreaView style={styles.safe} edges={['top']}><ScrollView contentContainerStyle={[styles.content, contentContainerStyle]} refreshControl={onRefresh ? <RefreshControl refreshing={refreshing} onRefresh={onRefresh} tintColor={colors.blue} /> : undefined}>{children}</ScrollView></SafeAreaView>;
}
export function Row({ children, style }) { return <View style={[styles.row, style]}>{children}</View>; }
export const styles = StyleSheet.create({ safe: { flex: 1, backgroundColor: colors.bg }, content: { padding: 20, paddingBottom: 32 }, row: { flexDirection: 'row', alignItems: 'center' } });