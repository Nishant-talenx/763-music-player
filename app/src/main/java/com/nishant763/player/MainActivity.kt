package com.nishant763.player
import android.Manifest
import android.content.ContentUris
import android.content.ComponentName
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.MediaStore
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture
import java.util.concurrent.Executor

data class Song(val id: Long,val title: String,val artist: String,val uri: Uri) {
 fun item()=MediaItem.Builder().setMediaId(id.toString()).setUri(uri).setMediaMetadata(MediaMetadata.Builder().setTitle(title).setArtist(artist).build()).build()
}
class MainActivity: ComponentActivity() {
 private var future: ListenableFuture<MediaController>?=null
 private val controller=mutableStateOf<MediaController?>(null)
 private val songs=mutableStateOf<List<Song>>(emptyList())
 private val audioPermission get()=if(Build.VERSION.SDK_INT>=33) Manifest.permission.READ_MEDIA_AUDIO else Manifest.permission.READ_EXTERNAL_STORAGE
 private val ask=registerForActivityResult(ActivityResultContracts.RequestPermission()){if(it) scan()}
 override fun onCreate(savedInstanceState: Bundle?){
  super.onCreate(savedInstanceState)
  future=MediaController.Builder(this,SessionToken(this,ComponentName(this,PlaybackService::class.java))).buildAsync()
  future?.addListener({try{controller.value=future?.get()}catch(_:Exception){}},Executor{it.run()})
  if(ContextCompat.checkSelfPermission(this,audioPermission)==PackageManager.PERMISSION_GRANTED)scan() else ask.launch(audioPermission)
  setContent {
   val list by remember{songs}; val player by remember{controller}
   Screen(list,player,{scan()},{shuffle->
    val q=if(shuffle)list.shuffled() else list
    if(q.isNotEmpty()){player?.setMediaItems(q.map{it.item()});player?.prepare();player?.play()}
   },{song->player?.setMediaItems(list.map{it.item()},list.indexOf(song),0L);player?.prepare();player?.play()})
  }
 }
 private fun scan(){
  val out=mutableListOf<Song>();val base=MediaStore.Audio.Media.EXTERNAL_CONTENT_URI
  val cols=arrayOf(MediaStore.Audio.Media._ID,MediaStore.Audio.Media.TITLE,MediaStore.Audio.Media.ARTIST)
  contentResolver.query(base,cols,"${MediaStore.Audio.Media.IS_MUSIC} != 0",null,"${MediaStore.Audio.Media.TITLE} ASC")?.use{c->
   val id=c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID);val t=c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE);val a=c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
   while(c.moveToNext()){val n=c.getLong(id);out+=Song(n,c.getString(t)?:"Unknown title",c.getString(a)?:"Unknown artist",ContentUris.withAppendedId(base,n))}
  };songs.value=out
 }
 override fun onDestroy(){future?.let{MediaController.releaseFuture(it)};super.onDestroy()}
}
@Composable fun Screen(songs:List<Song>,player:MediaController?,refresh:()->Unit,playAll:(Boolean)->Unit,playSong:(Song)->Unit){
 var query by remember{mutableStateOf("")};var playing by remember{mutableStateOf(false)};var title by remember{mutableStateOf("Nothing playing")};var artist by remember{mutableStateOf("Choose a track")}
 DisposableEffect(player){val l=object:Player.Listener{
  override fun onIsPlayingChanged(v:Boolean){playing=v}
  override fun onMediaMetadataChanged(m:MediaMetadata){title=m.title?.toString()?: "Nothing playing";artist=m.artist?.toString()?:""}
 };player?.addListener(l);onDispose{player?.removeListener(l)}}
 val red=Color(0xFFFF3452);val shown=songs.filter{it.title.contains(query,true)||it.artist.contains(query,true)}
 MaterialTheme(colorScheme=darkColorScheme(primary=red,background=Color(0xFF090909),surface=Color(0xFF181818))){
  Column(Modifier.fillMaxSize().background(Color(0xFF090909)).padding(horizontal=20.dp)){
   Spacer(Modifier.height(26.dp));Row(verticalAlignment=Alignment.CenterVertically){Text("763",fontSize=36.sp,fontWeight=FontWeight.Black,color=red);Spacer(Modifier.width(10.dp));Text("MUSIC",letterSpacing=4.sp,color=Color.LightGray);Spacer(Modifier.weight(1f));IconButton(onClick=refresh){Icon(Icons.Default.Refresh,"Refresh")}}
   Text("Your music. Your rules.",color=Color.Gray);Spacer(Modifier.height(20.dp))
   OutlinedTextField(query,{query=it},Modifier.fillMaxWidth(),placeholder={Text("Search songs or artists")},leadingIcon={Icon(Icons.Default.Search,null)},singleLine=true,shape=RoundedCornerShape(15.dp))
   Spacer(Modifier.height(12.dp));Row(horizontalArrangement=Arrangement.spacedBy(10.dp)){
    Button(onClick={playAll(false)},modifier=Modifier.weight(1f)){Icon(Icons.Default.PlayArrow,null);Text(" Play all")}
    OutlinedButton(onClick={playAll(true)},modifier=Modifier.weight(1f)){Icon(Icons.Default.Shuffle,null);Text(" Shuffle")}
   }
   Spacer(Modifier.height(20.dp));Row{Text("YOUR LIBRARY",color=Color.Gray,fontSize=11.sp,letterSpacing=2.sp);Spacer(Modifier.weight(1f));Text("${songs.size} TRACKS",color=red,fontSize=11.sp)}
   if(songs.isEmpty()){Box(Modifier.weight(1f).fillMaxWidth(),contentAlignment=Alignment.Center){Text("No music found. Add audio files, then tap refresh.",color=Color.Gray)}}
   else LazyColumn(Modifier.weight(1f),contentPadding=PaddingValues(vertical=8.dp)){items(shown){s->Row(Modifier.fillMaxWidth().clickable{playSong(s)}.padding(vertical=12.dp),verticalAlignment=Alignment.CenterVertically){Icon(Icons.Default.MusicNote,null,tint=red,modifier=Modifier.size(32.dp));Spacer(Modifier.width(12.dp));Column(Modifier.weight(1f)){Text(s.title,fontWeight=FontWeight.SemiBold);Text(s.artist,color=Color.Gray,fontSize=12.sp)};Icon(Icons.Default.PlayCircle,null,tint=red)}}}
   Surface(color=Color(0xFF181818),shape=RoundedCornerShape(18.dp),modifier=Modifier.fillMaxWidth().padding(bottom=12.dp)){
    Column(Modifier.padding(13.dp)){Text(title,fontWeight=FontWeight.Bold);Text(artist,color=Color.Gray,fontSize=12.sp);Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.Center,verticalAlignment=Alignment.CenterVertically){IconButton(onClick={player?.seekToPreviousMediaItem()}){Icon(Icons.Default.SkipPrevious,null)};IconButton(onClick={if(playing)player?.pause() else player?.play()}){Icon(if(playing)Icons.Default.PauseCircleFilled else Icons.Default.PlayCircleFilled,null,tint=red,modifier=Modifier.size(42.dp))};IconButton(onClick={player?.seekToNextMediaItem()}){Icon(Icons.Default.SkipNext,null)}}}
   }
  }
 }
}