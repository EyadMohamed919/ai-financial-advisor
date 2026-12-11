import React, { useState } from 'react';
import { LinearGradient } from 'expo-linear-gradient';
import { StyleSheet, Text, View, Pressable, TextInput } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';
import AntDesign from '@expo/vector-icons/AntDesign';
import Feather from '@expo/vector-icons/Feather';
import Fontisto from '@expo/vector-icons/Fontisto';
import MaterialIcons from '@expo/vector-icons/MaterialIcons';
import Octicons from '@expo/vector-icons/Octicons';

export default function HomeScreen() {
  const [barHeight, setBarHeight] = useState(0);
  const [message, setMessage] = useState('');

  return (
    <LinearGradient
      colors={['#000000', '#380053']}
      style={styles.gradientBackground}
    >
      <SafeAreaView style={styles.container}>
        {/* Top Bar */}
        <View style={styles.topBar} onLayout={(event) => setBarHeight(event.nativeEvent.layout.height)}>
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

        {/* Middle Container */}
        <View style={styles.middleContainer}>
          <Text style={styles.middleTitle}>TRY ASKING</Text>
          <Pressable style={styles.middleButton}>
            <View style={styles.middleButtonIcon}>
              <AntDesign name="stock" size={24} color="white" />
            </View>
            
            <Text numberOfLines={1} ellipsizeMode="tail" style={styles.middleButtonText}>Where did my money go this month?</Text>
            <Feather name="arrow-right-circle" size={18} color="white" />
          </Pressable>

          <Pressable style={styles.middleButton}>
            <View style={styles.middleButtonIcon}>
              <MaterialIcons name="account-balance-wallet" size={24} color="white" />
            </View>
            
            <Text numberOfLines={1} ellipsizeMode="tail" style={styles.middleButtonText}>Help me build a budget</Text>
            <Feather name="arrow-right-circle" size={18} color="white" />

          </Pressable>

          <Pressable style={styles.middleButton}>
            <View style={styles.middleButtonIcon}>
              <Octicons name="goal" size={22} color="white" />
            </View>
            
            <Text numberOfLines={1} ellipsizeMode="tail" style={styles.middleButtonText}>How can I save for a goal?</Text>
            <Feather name="arrow-right-circle" size={18} color="white" />
          </Pressable>
        </View>

        <View style={styles.inputBarWrapper}>
        <Pressable  style={styles.inputAddIcon}>
          <Feather name="plus" size={18} color="white" />
        </Pressable>
        <TextInput
          style={styles.inputBar}
          value={message}
          onChangeText={setMessage}
          placeholder="Ask about your money..."
          placeholderTextColor="#000000"
          multiline
          maxLength={500}
        />
        {/* onPress={handleSend} */}
        <Pressable  style={styles.inputButtonIcon}>
          <Feather name="arrow-right-circle" size={18} color="white" />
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

  // Middle
  middleContainer:{
    width:'98%',
    margin:"auto",
    height:"auto"

  },

  middleTitle:{
    color:"#cf87ff",
    fontWeight:"bold",
    fontSize:10,
    marginBottom:5
    
  },

  middleButton:{
    // width:'100%',
    height:50,
    // justifyContent:"left",
    alignItems:"center",
    backgroundColor:"#ffffff30",
    flexDirection:"row",
    color:"white",
    padding:5,
    paddingLeft:7,
    paddingRight:7,
    borderWidth:1,
    borderColor:"#ffffff50",
    borderRadius:10,
    marginBottom:8,
  },

  middleButtonText: {
    flex: 1,              // Stretches to fill the space between both icons
    fontSize: 11,
    color: 'white',
    marginLeft: 6,       // Adds clean spacing next to the left icon
    marginRight: 8,       // Prevents text from touching the right arrow
    textAlign: 'left',
    wordWrap:"no-wrap"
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

  inputBar:{
    flex: 1, 
    height:"100%",
    alignItems:"center",
    flexDirection:"row",
    color:"#000000",
    fontWeight:"light",
    fontSize:12,
    padding:5,
    paddingLeft:10,
    margin:"auto",
  },

  inputBarWrapper:{
    height:50,
    width:"100%",
    alignItems:"center",
    backgroundColor:"#ffffff99",
    flexDirection:"row",
    fontSize:12,
    padding:5,
    paddingLeft:7,
    paddingRight:7,
    borderWidth:1,
    borderColor:"#ffffff80",
    borderRadius:30,
    margin:"auto",
    marginTop:10,
    marginBottom:80,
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
