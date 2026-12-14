import React, { useState, useEffect } from 'react';
import { LinearGradient } from 'expo-linear-gradient';
import {
  StyleSheet,
  Text,
  View,
  Pressable,
  TextInput,
  KeyboardAvoidingView,
  Platform,
  Keyboard,
} from 'react-native';
import { Link } from 'expo-router';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import AntDesign from '@expo/vector-icons/AntDesign';
import Feather from '@expo/vector-icons/Feather';
import MaterialIcons from '@expo/vector-icons/MaterialIcons';
import Octicons from '@expo/vector-icons/Octicons';

export default function HomeScreen() {
  const [barHeight, setBarHeight] = useState(0);
  const [message, setMessage] = useState('');
  const [isKeyboardVisible, setIsKeyboardVisible] = useState(false);

  useEffect(() => {
    const showEvent = Platform.OS === 'ios' ? 'keyboardWillShow' : 'keyboardDidShow';
    const hideEvent = Platform.OS === 'ios' ? 'keyboardWillHide' : 'keyboardDidHide';

    const showListener = Keyboard.addListener(showEvent, () => setIsKeyboardVisible(true));
    const hideListener = Keyboard.addListener(hideEvent, () => setIsKeyboardVisible(false));

    return () => {
      showListener.remove();
      hideListener.remove();
    };
  }, []);

  return (
    <LinearGradient
      colors={['#000000', '#380053']}
      style={styles.gradientBackground}
    >
      <SafeAreaView style={styles.safeArea}>
        <KeyboardAvoidingView style={styles.container} behavior={Platform.OS === 'ios' ? 'padding' : 'height'}>
          {/* Top Bar */}
          <View style={styles.topBar} onLayout={(event) => setBarHeight(event.nativeEvent.layout.height)}>
            <Pressable style={[ styles.topBarButton, barHeight > 0 && { width: barHeight, height: barHeight }]}>
              <Ionicons name="menu" size={24} color="#ffffff" />
            </Pressable>

            <View style={styles.topBarFitBox}>
              <Text style={styles.topBarBigTitle}>AFA</Text>
              <Text style={styles.topBarSmallTitle}>AI Financial Advisor</Text>
            </View>

            <Pressable style={[styles.topBarButton, barHeight > 0 && { width: barHeight, height: barHeight }]}>
              <AntDesign name="audit" size={24} color="#ffffff" />
            </Pressable>
          </View>

          {/* Middle Container */}
          <View style={styles.middleContainer}>
            <Text style={styles.middleTitle}>TRY ASKING</Text>
            <Pressable style={styles.middleButton}>
              <View style={styles.middleButtonIcon}>
                <AntDesign name="stock" size={24} color="white" />
              </View>
              <Text
                numberOfLines={1}
                ellipsizeMode="tail"
                style={styles.middleButtonText}
              >
                Where did my money go this month?
              </Text>
              <Feather name="arrow-right-circle" size={18} color="white" />
            </Pressable>

            <Pressable style={styles.middleButton}>
              <View style={styles.middleButtonIcon}>
                <MaterialIcons
                  name="account-balance-wallet"
                  size={24}
                  color="white"
                />
              </View>
              <Text
                numberOfLines={1}
                ellipsizeMode="tail"
                style={styles.middleButtonText}
              >
                Help me build a budget
              </Text>
              <Feather name="arrow-right-circle" size={18} color="white" />
            </Pressable>

            <Pressable style={styles.middleButton}>
              <View style={styles.middleButtonIcon}>
                <Octicons name="goal" size={22} color="white" />
              </View>
              <Text
                numberOfLines={1}
                ellipsizeMode="tail"
                style={styles.middleButtonText}
              >
                How can I save for a goal?
              </Text>
              <Feather name="arrow-right-circle" size={18} color="white" />
            </Pressable>
          </View>

          {/* Bottom Input Bar */}
          <View
            style={[
              styles.inputBarWrapper,
              { marginBottom: isKeyboardVisible ? 10 : 80,
                backgroundColor: isKeyboardVisible ? "white" : "#FFFFFF95",
               },

            ]}
          >
            <Pressable style={styles.inputAddIcon}>
              <Feather name="plus" size={18} color="white" />
            </Pressable>
            <TextInput
              style={[
                styles.inputBar,
                { fontWeight: isKeyboardVisible ? 'bold' : '300' },
              ]}
              value={message}
              onChangeText={setMessage}
              placeholder="Ask about your money..."
              placeholderTextColor={isKeyboardVisible ? "#00000050": "#000000"}
              multiline
              maxLength={500}
            />
            <Link style={styles.inputButtonIcon} href="/chat" asChild>
              <Feather style={{margin:"auto", textAlign:"center", textAlignVertical:"center"}} name="arrow-right-circle" size={18} color="white" />
            </Link>
          </View>
        </KeyboardAvoidingView>
      </SafeAreaView>
    </LinearGradient>
  );
}

const styles = StyleSheet.create({
  gradientBackground: {
    flex: 1,
  },
  safeArea: {
    flex: 1,
  },
  container: {
    flex: 1,
    paddingHorizontal: 20,
    justifyContent: 'space-between',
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
    borderRadius: 10,
    borderWidth: 1,
    borderColor: '#ffffff50',
  },

  // Middle
  middleContainer: {
    width: '98%',
    alignSelf: 'center',
  },
  middleTitle: {
    color: '#cf87ff',
    fontWeight: 'bold',
    fontSize: 10,
    marginBottom: 5,
  },
  middleButton: {
    height: 50,
    alignItems: 'center',
    backgroundColor: '#ffffff30',
    flexDirection: 'row',
    padding: 5,
    paddingHorizontal: 7,
    borderWidth: 1,
    borderColor: '#ffffff50',
    borderRadius: 10,
    marginBottom: 8,
  },
  middleButtonText: {
    flex: 1,
    fontSize: 11,
    color: 'white',
    marginLeft: 6,
    marginRight: 8,
    textAlign: 'left',
  },
  middleButtonIcon: {
    height: '90%',
    aspectRatio: 1,
    backgroundColor: '#80008080',
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 1,
    borderColor: '#ffffff50',
    borderRadius: 8,
  },

  // Input Bar
  inputBarWrapper: {
    height: 50,
    width: '100%',
    alignItems: 'center',
    backgroundColor: '#ffffff',
    flexDirection: 'row',
    padding: 5,
    paddingHorizontal: 7,
    borderWidth: 1,
    borderColor: '#ffffff80',
    borderRadius: 30,
    transitionDuration: "1s",
    transitionProperty:"all"
  },
  inputBar: {
    flex: 1,
    height: '100%',
    color: '#000000',
    textAlignVertical:"center",
    justifyContent:"center",
    alignContent:"center",
    fontWeight: '300',
    fontSize: 12,
    paddingVertical: 5,
    paddingLeft: 10,
  },
  inputButtonIcon: {
    height: '90%',
    aspectRatio: 1,
    backgroundColor: '#a100a1',
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 1,
    borderColor: '#ffffff50',
    borderRadius: 20,
  },
  inputAddIcon: {
    height: '90%',
    aspectRatio: 1,
    backgroundColor: '#ef7fef',
    justifyContent: 'center',
    alignItems: 'center',
    borderWidth: 1,
    borderColor: '#fea6fe',
    borderRadius: 20,
  },
});
