import React, { useState } from 'react';
import { LinearGradient } from 'expo-linear-gradient';
import { StyleSheet, Text, View, Pressable } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import AntDesign from '@expo/vector-icons/AntDesign';


export default function HomeScreen() {
  const [barHeight, setBarHeight] = useState(0);

  return (
    <LinearGradient
      colors={['#000000', '#380053']}
      style={styles.gradientBackground}
    >
      <SafeAreaView style={styles.container}>
        {/* Top Bar */}
        <View
          style={styles.topBar}
          onLayout={(event) => setBarHeight(event.nativeEvent.layout.height)}
        >
          <Pressable style={[styles.topBarButton, barHeight > 0 && { width: barHeight, height: barHeight },]}>
            <Ionicons name="menu" size={24} color="#ffffff" />
          </Pressable>

          <View style={styles.topBarFitBox}>
            <Text style={styles.topBarBigTitle}>AFA</Text>
            <Text style={styles.topBarSmallTitle}>AI Financial Advisor</Text>
          </View>

          <Pressable style={[styles.topBarButton, barHeight > 0 && { width: barHeight, height: barHeight },]}>
            <AntDesign name="audit" size={24} color="#ffffff" />
          </Pressable>

        </View>
      </SafeAreaView>
    </LinearGradient>
  );
}

const styles = StyleSheet.create({
  gradientBackground: {
    flex: 1,
  },
  container: {
    flex: 1,
    paddingHorizontal: 20,
  },
  topBar: {
    width: '100%',
    marginTop: 20,
    justifyContent: 'space-between',
    flexDirection: 'row',
    alignItems: 'center',
  },
  topBarFitBox: {
    alignItems: 'center',
    justifyContent: 'center',
    flexDirection: 'column',
  },
  topBarBigTitle: {
    fontSize: 18,
    fontWeight: 'bold',
    color: '#ffffff',
  },
  topBarSmallTitle: {
    fontSize: 14,
    fontWeight: 'bold',
    opacity: 0.6,
    color: '#ffffff',
  },
  topBarButton: {
    backgroundColor: '#ff80ff20',
    alignItems: 'center',
    justifyContent: 'center',
    borderRadius:10,
    borderWidth:1,
    borderColor:"#ffffff50",
  },
  buttonText: {
    color: '#ffffff',
    fontWeight: 'bold',
  },
});
