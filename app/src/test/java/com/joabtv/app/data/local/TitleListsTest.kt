// NARVISION: modificado/adicionado por Sector608 ao derivar do JOTV (base 33f46eb).
package com.joabtv.app.data.local
import com.joabtv.app.domain.model.*
import org.junit.Test
import org.junit.Assert.*
class TitleListsTest {
    @Test fun populatedListsRequireTwoConfirmationsAndStorageKeysAreProfileScoped() {
        assertEquals(1,TitleLists.confirmationsToDelete(TitleList("1","A")))
        assertEquals(2,TitleLists.confirmationsToDelete(TitleList("1","A",listOf(item(1)))))
        assertNotEquals(scopedKey("title_lists_v1","a"),scopedKey("title_lists_v1","b"))
    }
    private fun item(id:Int,type:MediaType=MediaType.MOVIE)=MovieItem(id,"tmdb:$id","Título $id","","poster","backdrop","2026",0.0,type=type)
    @Test fun roundTripAndEmptyList() {
        val lists=listOf(TitleList("1","Animes",listOf(item(1))),TitleList("2","Séries"))
        assertEquals(lists,TitleLists.decode(TitleLists.encode(lists)))
    }
    @Test fun addIsIdempotentAndSeparatesMoviesFromSeries() {
        val list=TitleLists.add(TitleLists.add(TitleList("1","A"),item(1)),item(1))
        assertEquals(1,list.items.size)
        assertEquals(2,TitleLists.add(list,item(1,MediaType.SERIES)).items.size)
    }
    @Test fun listsRemainIndependentAndDecodeInvalidInputSafely() {
        val a=TitleList("a","A");val b=TitleList("b","B")
        assertTrue(b.items.isEmpty());assertEquals(1,TitleLists.add(a,item(1)).items.size)
        assertTrue(TitleLists.decode("invalid").isEmpty())
    }
}
