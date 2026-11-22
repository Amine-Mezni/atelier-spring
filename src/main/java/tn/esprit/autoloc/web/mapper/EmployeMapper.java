package tn.esprit.autoloc.web.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import tn.esprit.autoloc.domain.Employe;
import tn.esprit.autoloc.web.dto.EmployeDTO;

import java.util.List;

@Mapper(componentModel = "spring")
public interface EmployeMapper {

    @Mapping(source = "agence.idAgence", target = "idAgence")
    @Mapping(source = "agence.nom", target = "nomAgence")
    EmployeDTO toDto(Employe employe);

    List<EmployeDTO> toDtoList(List<Employe> employes);

    @Mapping(target = "agence", ignore = true)
    Employe toEntity(EmployeDTO dto);
}
