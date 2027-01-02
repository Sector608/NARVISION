// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.ui.common

import androidx.compose.runtime.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.key.*
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import com.joabtv.app.data.local.*
import com.joabtv.app.domain.model.MovieItem
import com.joabtv.app.data.remote.dto.toMovieItem
import com.joabtv.app.ui.tv.LongPressRelease
import com.joabtv.app.data.calendar.CalendarEngine as E

@HiltViewModel
class TitleActionsViewModel @Inject constructor(
    private val prefs: PlatformPrefs,
    private val library: com.joabtv.app.data.repository.LibraryRepository,
    private val calendar: com.joabtv.app.data.calendar.CalendarRepository,
    private val tmdb: com.joabtv.app.data.remote.TmdbApiService,
) : ViewModel() {
    val lists=prefs.titleListsFlow.stateIn(viewModelScope,SharingStarted.WhileSubscribed(5000),emptyList())
    var note by mutableStateOf("")
    fun create(name:String, item:MovieItem? = null):Boolean {
        val clean=name.trim().take(60);val old=prefs.titleLists
        if(clean.isBlank() || old.any { it.name.equals(clean,true) } || old.size>=100) { note="Escolha um nome diferente, com até 60 caracteres (máximo de 100 listas).";return false }
        prefs.titleLists=old+TitleList(java.util.UUID.randomUUID().toString(),clean,listOfNotNull(item));note=if(item==null) "Lista criada" else "Lista criada e título adicionado"
        return true
    }
    fun put(id:String,item:MovieItem) {
        val target=prefs.titleLists.firstOrNull {it.id==id} ?: return
        if(target.items.size>=1000 && target.items.none {TitleLists.key(it)==TitleLists.key(item)}) {note="Esta lista atingiu o limite de 1000 títulos.";return}
        prefs.titleLists=prefs.titleLists.map { if(it.id==id) TitleLists.add(it,item) else it };note="Adicionado à lista"
    }
    fun remove(id:String,item:MovieItem) { prefs.titleLists=prefs.titleLists.map { if(it.id==id) it.copy(items=it.items.filterNot { i -> TitleLists.key(i)==TitleLists.key(item) }) else it } }
    fun delete(id:String) { prefs.titleLists=prefs.titleLists.filterNot { it.id==id } }
    private val identified = mutableMapOf<String,MovieItem>()
    private suspend fun identify(item:MovieItem):MovieItem? {
        if(item.tmdbId>0)return item
        val key=TitleLists.key(item)
        identified[key]?.let {return it}
        val imdb=item.imdbId.ifBlank {item.embedId}.takeIf {Regex("tt[0-9]+").matches(it)} ?: return null
        val found=tmdb.findByImdb(imdb,apiKey=prefs.tmdbApiKey)
        val dto=(if(item.type.name=="SERIES") found.tvResults else found.movieResults).firstOrNull() ?: return null
        val result=dto.toMovieItem(imdb).copy(type=item.type)
        if(identified.size>=200)identified.clear()
        identified[key]=result
        return result
    }
    fun save(item:MovieItem) { val profile=prefs.profileId.value;viewModelScope.launch {
        try {
            val resolved=identify(item)
            if(prefs.profileId.value!=profile)return@launch
            if(resolved==null) {note="Não foi possível identificar o título no TMDB. Abra os detalhes para tentar novamente.";return@launch}
            library.saveToList(resolved,profile);note="Adicionado à Minha Lista"
        } catch(e:kotlinx.coroutines.CancellationException) {throw e} catch(_:Exception) {note="Não foi possível salvar o título. Tente novamente."}
    } }
    suspend fun canCalendar(item:MovieItem):Boolean {
        val profile=prefs.profileId.value
        val resolved=identify(item) ?: return false
        val allowed=if(resolved.type.name=="SERIES") E.detailOffer(tmdb.getSeriesDetail(resolved.tmdbId,apiKey=prefs.tmdbApiKey),com.joabtv.app.data.calendar.CalendarRepository.today())
        else E.detailOffer(tmdb.getMovieDetail(resolved.tmdbId,apiKey=prefs.tmdbApiKey),com.joabtv.app.data.calendar.CalendarRepository.today())
        return allowed && prefs.profileId.value==profile
    }
    fun calendar(item:MovieItem) {
        val profile=prefs.profileId.value
        viewModelScope.launch {
            try {
                if(!canCalendar(item) || prefs.profileId.value!=profile) { note="Este título não oferece adição ao calendário de lançamentos.";return@launch }
                val resolved=identify(item) ?: return@launch
                val k=E.keyOf(resolved.type.name,resolved.tmdbId);val base=calendar.baseSources(k)
                if(prefs.profileId.value!=profile)return@launch
                val extra=com.joabtv.app.data.calendar.CalExtra(resolved.title,resolved.posterUrl,resolved.backdropUrl,resolved.year)
                val st=calendar.readState(profile)
                if(!E.isOn(st,k,base)) calendar.update(profile) { E.toggleDetail(it,k,base,extra,System.currentTimeMillis()) }
                note="No calendário de lançamentos"
                calendar.scope.launch { runCatching {
                    calendar.loadFacts()
                    if(E.stale(calendar.facts.value[k],System.currentTimeMillis(),com.joabtv.app.data.calendar.CalendarRepository.today())) calendar.fetch(k)
                } }
            } catch(e:kotlinx.coroutines.CancellationException) { throw e } catch(_:Exception) { note="Não foi possível consultar o calendário. Tente novamente." }
        }
    }
}
private fun Modifier.releaseGuard() = onPreviewKeyEvent { e ->
    if(e.key in listOf(Key.DirectionCenter,Key.Enter,Key.NumPadEnter)) LongPressRelease.consume(e.type==KeyEventType.KeyDown,e.nativeKeyEvent.repeatCount,e.nativeKeyEvent.downTime) else false
}
@Composable
fun TitleActionRows(item:MovieItem, onDetails:()->Unit, onDismiss:()->Unit, vm:TitleActionsViewModel=hiltViewModel()) {
    var choose by remember { mutableStateOf(false) }
    var eligible by remember(item) { mutableStateOf<Boolean?>(null) }
    LaunchedEffect(item) { vm.note="";eligible=runCatching { vm.canCalendar(item) }.getOrDefault(false) }
    val lists by vm.lists.collectAsStateWithLifecycle()
    com.joabtv.app.ui.tv.TvButton("Adicionar à Minha Lista",{vm.save(item)},Modifier.fillMaxWidth())
    com.joabtv.app.ui.tv.TvButton("Adicionar à lista personalizada",{choose=!choose},Modifier.fillMaxWidth())
    if(choose) Column(Modifier.fillMaxWidth().padding(start=16.dp),verticalArrangement=Arrangement.spacedBy(6.dp)) {
        if(lists.isEmpty()) Text("Nenhuma lista criada. Crie uma na tela Minha Lista.",color=com.joabtv.app.ui.theme.TextSecondary)
        lists.forEach { list -> key(list.id) {
            com.joabtv.app.ui.tv.TvButton("${list.name} (${list.items.size})",{vm.put(list.id,item)},Modifier.fillMaxWidth())
        } }
    }
    com.joabtv.app.ui.tv.TvButton(if(eligible==null) "Consultando lançamentos…" else "Adicionar ao Calendário",{vm.calendar(item)},Modifier.fillMaxWidth(),enabled=eligible==true)
    if(vm.note.isNotBlank()) Text(vm.note,color=com.joabtv.app.ui.theme.TextSecondary)
}
@Composable
fun TitleActionsDialog(item:MovieItem, onDismiss:()->Unit, onDetails:()->Unit, previous:(()->Unit)? = null) {
    val first=remember { androidx.compose.ui.focus.FocusRequester() }
    val tv=LocalIsTv.current
    LaunchedEffect(tv) { if(tv) {kotlinx.coroutines.delay(100);runCatching {first.requestFocus()}} }
    com.joabtv.app.ui.tv.TvSourcePanel(item.title,"",onDismiss) {
        com.joabtv.app.ui.tv.TvButton("Ver detalhes",onDetails,Modifier.fillMaxWidth().then(Modifier.focusRequester(first)))
        TitleActionRows(item,onDetails,onDismiss)
        previous?.let { action -> com.joabtv.app.ui.tv.TvButton("Remover da Minha Lista",{onDismiss();action()},Modifier.fillMaxWidth()) }
        com.joabtv.app.ui.tv.TvButton("Fechar",onDismiss,Modifier.fillMaxWidth())
    }
}
@Composable
fun TitleListsButton(onItem:(MovieItem)->Unit, onSelectionChange:(Boolean)->Unit = {}, vm:TitleActionsViewModel=hiltViewModel()) {
    val lists by vm.lists.collectAsStateWithLifecycle()
    var creating by remember {mutableStateOf(false)}
    var selected by remember {mutableStateOf<String?>(null)}
    var deleting by remember {mutableStateOf<TitleList?>(null)}
    val current=lists.firstOrNull {it.id==selected}
    LaunchedEffect(current?.id) {onSelectionChange(current!=null)}
    Column(Modifier.fillMaxWidth(),verticalArrangement=Arrangement.spacedBy(8.dp)) {
        TextButton(onClick={vm.note="";creating=true}) {Text("Criar nova lista")}
        androidx.compose.foundation.lazy.LazyRow(horizontalArrangement=Arrangement.spacedBy(8.dp)) {
            item { FilterChip(selected=selected==null,onClick={selected=null},label={Text("Minha Lista")}) }
            items(lists.size,key={lists[it].id}) { i -> val list=lists[i]
                FilterChip(selected=selected==list.id,onClick={selected=list.id},label={Text("${list.name} (${list.items.size})")})
            }
        }
        current?.let { list ->
            Row(Modifier.fillMaxWidth(),horizontalArrangement=Arrangement.SpaceBetween) {
                Text(list.name,color=com.joabtv.app.ui.theme.TextPrimary)
                TextButton(onClick={deleting=list}) {Text("Excluir lista")}
            }
            if(list.items.isEmpty()) Text("Esta lista está vazia.",color=com.joabtv.app.ui.theme.TextSecondary)
            androidx.compose.foundation.lazy.LazyRow(horizontalArrangement=Arrangement.spacedBy(12.dp)) {
                items(list.items.size,key={TitleLists.key(list.items[it])}) { i -> val title=list.items[i]
                    Column {
                        if(LocalIsTv.current) com.joabtv.app.ui.tv.TvPoster(title,{onItem(title)})
                        else PosterCard(title,{onItem(title)},modifier=Modifier.width(120.dp))
                        TextButton(onClick={vm.remove(list.id,title)}) {Text("Remover da lista")}
                    }
                }
            }
        }
    }
    if(creating) CreateTitleListDialog({creating=false},vm)
    deleting?.let { list -> DeleteTitleListDialog(list,{vm.delete(list.id);selected=null;deleting=null},{deleting=null}) }
}

@Composable
private fun CreateTitleListDialog(close:()->Unit,vm:TitleActionsViewModel) {
    var name by remember {mutableStateOf("")}
    AlertDialog(onDismissRequest=close,title={Text("Criar nova lista")},text={
        Column {
            TvFormField(name,{name=it.take(60)},label={Text("Nome da nova lista")},singleLine=true)
            if(vm.note.isNotBlank())Text(vm.note)
        }
    },confirmButton={TextButton(onClick={if(vm.create(name))close()},enabled=name.isNotBlank()){Text("Criar")}},
        dismissButton={TextButton(onClick=close){Text("Cancelar")}})
}

@Composable
private fun DeleteTitleListDialog(list:TitleList,delete:()->Unit,close:()->Unit) {
    var second by remember(list.id) {mutableStateOf(false)}
    AlertDialog(onDismissRequest=close,title={Text(if(second) "Tem certeza que deseja excluir?" else "Excluir ${list.name}?")},
        text={Text(if(list.items.isNotEmpty()) "Esta lista possui ${list.items.size} títulos. As outras listas e a Minha Lista serão preservadas." else "Esta lista está vazia.")},
        confirmButton={TextButton(onClick={if(TitleLists.confirmationsToDelete(list)==2 && !second)second=true else delete()}){Text("Sim, excluir")}},
        dismissButton={TextButton(onClick=close){Text("Não, cancelar")}})
}
