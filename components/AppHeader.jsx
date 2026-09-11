import { StyleSheet, Text, View } from 'react-native';
import { colors } from '../constants/theme';
export default function AppHeader({ eyebrow, title, subtitle }) {
  return <View style={styles.wrap}><Text style={styles.eyebrow}>{eyebrow}</Text><Text style={styles.title}>{title}</Text>{subtitle ? <Text style={styles.subtitle}>{subtitle}</Text> : null}</View>;
}
const styles = StyleSheet.create({ wrap: { marginBottom: 22 }, eyebrow: { color: colors.teal, fontSize: 12, fontWeight: '700', letterSpacing: 1 }, title: { color: colors.ink, fontSize: 30, fontWeight: '800', marginTop: 5 }, subtitle: { color: colors.muted, marginTop: 6, fontSize: 14 } });