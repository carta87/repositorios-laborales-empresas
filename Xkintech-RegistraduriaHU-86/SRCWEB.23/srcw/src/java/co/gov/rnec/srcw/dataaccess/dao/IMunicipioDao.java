package co.gov.rnec.srcw.dataaccess.dao;

import java.util.List;

import co.gov.rnec.srcw.model.Mpio;

public interface IMunicipioDao {

    public List<Mpio> buscarTodos();

    public Mpio buscarporId(Integer codMpio);
    // Adicion por HU-45, Nitolo inicia
    public List<Integer> obtMpios(String mpio);
    
    public String obtNombreMpio(Integer codPais, Short codDepto, Integer mpio);
    // Adicion por HU-45, Nitolo Finaliza
}
