'use client'
import {
  useMutation,
  useQuery
} from '@tanstack/react-query';
import type {
  DataTag,
  DefinedInitialDataOptions,
  DefinedUseQueryResult,
  MutationFunction,
  QueryClient,
  QueryFunction,
  QueryKey,
  UndefinedInitialDataOptions,
  UseMutationOptions,
  UseMutationResult,
  UseQueryOptions,
  UseQueryResult
} from '@tanstack/react-query';

import {
  apiBaseUrl
} from '../../mutator';

import type {
  AcademicPatternResponse,
  AcceptInvitationRequest,
  AcceptInvitationResponse,
  AccessRequestDetail,
  ActivateFacultyResponse,
  AddProgramSubjectRequest,
  AddProgramSubjectResponse,
  ApiProblemDetails,
  ApproveAccessRequestRequest,
  CheckEmailRequest,
  CheckPrimaryPhoneNumberRequest,
  CheckStaffIdRequest,
  CheckUsnRequest,
  CheckUsnResponse,
  CreateAcademicPatternRequest,
  CreateAccessRequestRequest,
  CreateAccessRequestResponse,
  CreateFacultyRequest,
  CreateFacultyResponse,
  CreateInstitutionRequest,
  CreateInstitutionResponse,
  CreateProgramClassRequest,
  CreateProgramClassResponse,
  CreateProgramRequest,
  CreateProgramResponse,
  CreateStudentRequest,
  CreateStudentResponse,
  CreateSubjectRequest,
  CreateSubjectResponse,
  CreateSubjectTypeRequest,
  CreateSubjectTypeResponse,
  CsrfTokenResponse,
  CurrentUserResponse,
  EmailOtpRequest,
  FacultyAvailabilityResponse,
  FacultyResponse,
  GetCsrfTokenParams,
  InstitutionResponse,
  InvitationPreviewResponse,
  ListArchivedProgramSubjectsParams,
  ListArchivedSubjectTypesParams,
  ListArchivedSubjectsParams,
  ListFacultyParams,
  ListInactiveFacultyParams,
  ListParams,
  ListProgramClassesParams,
  ListProgramSubjectsParams,
  ListProgramsParams,
  ListStudentsParams,
  ListSubjectTypesParams,
  ListSubjectsParams,
  OtpRequest,
  PageResponseAccessRequestSummary,
  PageResponseFacultyResponse,
  PageResponseProgramClassResponse,
  PageResponseProgramResponse,
  PageResponseProgramSubjectResponse,
  PageResponseStudentResponse,
  PageResponseSubjectResponse,
  PageResponseSubjectTypeResponse,
  PreviewInvitationParams,
  ProgramAliasAvailabilityRequest,
  ProgramAliasAvailabilityResponse,
  ProgramArchiveResponse,
  ProgramClassAliasAvailabilityRequest,
  ProgramClassAliasAvailabilityResponse,
  ProgramClassResponse,
  ProgramResponse,
  ProgramSubjectArchiveResponse,
  ProgramSubjectResponse,
  RejectAccessRequestRequest,
  StudentActivationResponse,
  StudentResponse,
  SubjectAliasAvailabilityRequest,
  SubjectAliasAvailabilityResponse,
  SubjectArchiveResponse,
  SubjectResponse,
  SubjectTypeArchiveResponse,
  SubjectTypeResponse,
  UpdateAcademicPatternRequest,
  UpdateAccessRequestRequest,
  UpdateFacultyRequest,
  UpdateFacultyStaffIdRequest,
  UpdateFacultyStaffIdResponse,
  UpdateInstitutionDetailsRequest,
  UpdateInstitutionSlugRequest,
  UpdateProgramAliasRequest,
  UpdateProgramClassAliasRequest,
  UpdateProgramClassAliasResponse,
  UpdateProgramClassNameRequest,
  UpdateProgramClassNameResponse,
  UpdateProgramNameRequest,
  UpdateProgramSubjectDescriptionRequest,
  UpdateStudentPhoneRequest,
  UpdateStudentRequest,
  UpdateSubjectRequest,
  UpdateSubjectTypeNameRequest,
  UpdateUsnRequest,
  UpdateUsnResponse,
  VerifyEmailRequest,
  VerifyOtpRequest
} from '../models';

import { apiFetchData } from '../../mutator';
import type { ErrorType , BodyType } from '../../mutator';


type SecondParameter<T extends (...args: never) => unknown> = Parameters<T>[1];



const withQueryKey = <T extends object, K>(query: T, queryKey: K): T & { queryKey: K } => {
  const result = { queryKey } as T & { queryKey: K };
  for (const key of Object.keys(query)) {
    // The explicit queryKey always wins, matching the previous
    // `{ ...query, queryKey }` spread where it was set last.
    if (key === 'queryKey') continue;
    Object.defineProperty(result, key, {
      enumerable: true,
      configurable: true,
      get: () => (query as Record<string, unknown>)[key],
    });
  }
  return result;
};

export const getListAcademicPatternsUrl = (organizationId: string,) => {




  return `${apiBaseUrl()}/v1/academic-patterns/${organizationId}`
}

export const listAcademicPatterns = async (organizationId: string, options?: Parameters<typeof apiFetchData>[1]): Promise<unknown> => {

  return apiFetchData<unknown>(getListAcademicPatternsUrl(organizationId),
  {
    ...options,
    method: 'GET'


  }
);}





export const getListAcademicPatternsQueryKey = (organizationId: string,) => {
    return [
    `${apiBaseUrl()}/v1/academic-patterns/${organizationId}`
    ] as const;
    }


export const getListAcademicPatternsQueryOptions = <TData = Awaited<ReturnType<typeof listAcademicPatterns>>, TError = ErrorType<ApiProblemDetails>>(organizationId: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listAcademicPatterns>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getListAcademicPatternsQueryKey(organizationId);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof listAcademicPatterns>>> = ({ signal }) => listAcademicPatterns(organizationId, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: organizationId !== null && organizationId !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof listAcademicPatterns>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ListAcademicPatternsQueryResult = NonNullable<Awaited<ReturnType<typeof listAcademicPatterns>>>
export type ListAcademicPatternsQueryError = ErrorType<ApiProblemDetails>


export function useListAcademicPatterns<TData = Awaited<ReturnType<typeof listAcademicPatterns>>, TError = ErrorType<ApiProblemDetails>>(
 organizationId: string, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof listAcademicPatterns>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof listAcademicPatterns>>,
          TError,
          Awaited<ReturnType<typeof listAcademicPatterns>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListAcademicPatterns<TData = Awaited<ReturnType<typeof listAcademicPatterns>>, TError = ErrorType<ApiProblemDetails>>(
 organizationId: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listAcademicPatterns>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof listAcademicPatterns>>,
          TError,
          Awaited<ReturnType<typeof listAcademicPatterns>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListAcademicPatterns<TData = Awaited<ReturnType<typeof listAcademicPatterns>>, TError = ErrorType<ApiProblemDetails>>(
 organizationId: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listAcademicPatterns>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useListAcademicPatterns<TData = Awaited<ReturnType<typeof listAcademicPatterns>>, TError = ErrorType<ApiProblemDetails>>(
 organizationId: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listAcademicPatterns>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getListAcademicPatternsQueryOptions(organizationId,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getCreateAcademicPatternUrl = (organizationId: string,) => {




  return `${apiBaseUrl()}/v1/academic-patterns/${organizationId}`
}

export const createAcademicPattern = async (organizationId: string,
    createAcademicPatternRequest: CreateAcademicPatternRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<AcademicPatternResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<AcademicPatternResponse>(getCreateAcademicPatternUrl(organizationId),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(createAcademicPatternRequest)
  }
);}





export const getCreateAcademicPatternMutationKey = () => ['createAcademicPattern'] as const;

export const getCreateAcademicPatternMutationOptions = <TError = ErrorType<ApiProblemDetails>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createAcademicPattern>>, TError,CreateAcademicPatternMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof createAcademicPattern>>, TError,CreateAcademicPatternMutationVariables, TContext> => {

const mutationKey = getCreateAcademicPatternMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof createAcademicPattern>>, CreateAcademicPatternMutationVariables> = (props) => {
          const {organizationId,data} = props ?? {};

          return  createAcademicPattern(organizationId,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type CreateAcademicPatternMutationResult = NonNullable<Awaited<ReturnType<typeof createAcademicPattern>>>
    export type CreateAcademicPatternMutationBody = BodyType<CreateAcademicPatternRequest>
    export type CreateAcademicPatternMutationError = ErrorType<ApiProblemDetails>
    export type CreateAcademicPatternMutationVariables = {organizationId: string;data: BodyType<CreateAcademicPatternRequest>}

    export const useCreateAcademicPattern = <TError = ErrorType<ApiProblemDetails>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createAcademicPattern>>, TError,CreateAcademicPatternMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof createAcademicPattern>>,
        TError,
        CreateAcademicPatternMutationVariables,
        TContext
      > => {
      return useMutation(getCreateAcademicPatternMutationOptions(options), queryClient);
    }

export const getDeleteAcademicPatternUrl = (organizationId: string,
    patternId: string,) => {




  return `${apiBaseUrl()}/v1/academic-patterns/${organizationId}/${patternId}`
}

export const deleteAcademicPattern = async (organizationId: string,
    patternId: string, options?: Parameters<typeof apiFetchData>[1]): Promise<void> => {

  return apiFetchData<void>(getDeleteAcademicPatternUrl(organizationId,patternId),
  {
    ...options,
    method: 'DELETE'


  }
);}





export const getDeleteAcademicPatternMutationKey = () => ['deleteAcademicPattern'] as const;

export const getDeleteAcademicPatternMutationOptions = <TError = ErrorType<ApiProblemDetails>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof deleteAcademicPattern>>, TError,DeleteAcademicPatternMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof deleteAcademicPattern>>, TError,DeleteAcademicPatternMutationVariables, TContext> => {

const mutationKey = getDeleteAcademicPatternMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof deleteAcademicPattern>>, DeleteAcademicPatternMutationVariables> = (props) => {
          const {organizationId,patternId} = props ?? {};

          return  deleteAcademicPattern(organizationId,patternId,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type DeleteAcademicPatternMutationResult = NonNullable<Awaited<ReturnType<typeof deleteAcademicPattern>>>

    export type DeleteAcademicPatternMutationError = ErrorType<ApiProblemDetails>
    export type DeleteAcademicPatternMutationVariables = {organizationId: string;patternId: string}

    export const useDeleteAcademicPattern = <TError = ErrorType<ApiProblemDetails>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof deleteAcademicPattern>>, TError,DeleteAcademicPatternMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof deleteAcademicPattern>>,
        TError,
        DeleteAcademicPatternMutationVariables,
        TContext
      > => {
      return useMutation(getDeleteAcademicPatternMutationOptions(options), queryClient);
    }

export const getGetAcademicPatternUrl = (organizationId: string,
    patternId: string,) => {




  return `${apiBaseUrl()}/v1/academic-patterns/${organizationId}/${patternId}`
}

export const getAcademicPattern = async (organizationId: string,
    patternId: string, options?: Parameters<typeof apiFetchData>[1]): Promise<unknown> => {

  return apiFetchData<unknown>(getGetAcademicPatternUrl(organizationId,patternId),
  {
    ...options,
    method: 'GET'


  }
);}





export const getGetAcademicPatternQueryKey = (organizationId: string,
    patternId: string,) => {
    return [
    `${apiBaseUrl()}/v1/academic-patterns/${organizationId}/${patternId}`
    ] as const;
    }


export const getGetAcademicPatternQueryOptions = <TData = Awaited<ReturnType<typeof getAcademicPattern>>, TError = ErrorType<ApiProblemDetails>>(organizationId: string,
    patternId: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof getAcademicPattern>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getGetAcademicPatternQueryKey(organizationId,patternId);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof getAcademicPattern>>> = ({ signal }) => getAcademicPattern(organizationId,patternId, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: organizationId !== null && organizationId !== undefined && patternId !== null && patternId !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof getAcademicPattern>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type GetAcademicPatternQueryResult = NonNullable<Awaited<ReturnType<typeof getAcademicPattern>>>
export type GetAcademicPatternQueryError = ErrorType<ApiProblemDetails>


export function useGetAcademicPattern<TData = Awaited<ReturnType<typeof getAcademicPattern>>, TError = ErrorType<ApiProblemDetails>>(
 organizationId: string,
    patternId: string, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof getAcademicPattern>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof getAcademicPattern>>,
          TError,
          Awaited<ReturnType<typeof getAcademicPattern>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useGetAcademicPattern<TData = Awaited<ReturnType<typeof getAcademicPattern>>, TError = ErrorType<ApiProblemDetails>>(
 organizationId: string,
    patternId: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof getAcademicPattern>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof getAcademicPattern>>,
          TError,
          Awaited<ReturnType<typeof getAcademicPattern>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useGetAcademicPattern<TData = Awaited<ReturnType<typeof getAcademicPattern>>, TError = ErrorType<ApiProblemDetails>>(
 organizationId: string,
    patternId: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof getAcademicPattern>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useGetAcademicPattern<TData = Awaited<ReturnType<typeof getAcademicPattern>>, TError = ErrorType<ApiProblemDetails>>(
 organizationId: string,
    patternId: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof getAcademicPattern>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getGetAcademicPatternQueryOptions(organizationId,patternId,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getUpdateAcademicPatternUrl = (organizationId: string,
    patternId: string,) => {




  return `${apiBaseUrl()}/v1/academic-patterns/${organizationId}/${patternId}`
}

export const updateAcademicPattern = async (organizationId: string,
    patternId: string,
    updateAcademicPatternRequest: UpdateAcademicPatternRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<unknown> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<unknown>(getUpdateAcademicPatternUrl(organizationId,patternId),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateAcademicPatternRequest)
  }
);}





export const getUpdateAcademicPatternMutationKey = () => ['updateAcademicPattern'] as const;

export const getUpdateAcademicPatternMutationOptions = <TError = ErrorType<ApiProblemDetails>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateAcademicPattern>>, TError,UpdateAcademicPatternMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof updateAcademicPattern>>, TError,UpdateAcademicPatternMutationVariables, TContext> => {

const mutationKey = getUpdateAcademicPatternMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof updateAcademicPattern>>, UpdateAcademicPatternMutationVariables> = (props) => {
          const {organizationId,patternId,data} = props ?? {};

          return  updateAcademicPattern(organizationId,patternId,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateAcademicPatternMutationResult = NonNullable<Awaited<ReturnType<typeof updateAcademicPattern>>>
    export type UpdateAcademicPatternMutationBody = BodyType<UpdateAcademicPatternRequest>
    export type UpdateAcademicPatternMutationError = ErrorType<ApiProblemDetails>
    export type UpdateAcademicPatternMutationVariables = {organizationId: string;patternId: string;data: BodyType<UpdateAcademicPatternRequest>}

    export const useUpdateAcademicPattern = <TError = ErrorType<ApiProblemDetails>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateAcademicPattern>>, TError,UpdateAcademicPatternMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof updateAcademicPattern>>,
        TError,
        UpdateAcademicPatternMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateAcademicPatternMutationOptions(options), queryClient);
    }

export const getListUrl = (params?: ListParams,) => {
  const normalizedParams = new URLSearchParams();

  Object.entries(params || {}).forEach(([key, value]) => {
    const explodeParameters = ["sort"];

    if (Array.isArray(value) && explodeParameters.includes(key)) {
      value.forEach((v) => {
        normalizedParams.append(key, v === null ? 'null' : String(v));
      });
      return;
    }

    if (value !== undefined) {
      normalizedParams.append(key, value === null ? 'null' : String(value))
    }
  });

  const stringifiedParams = normalizedParams.toString();

  return stringifiedParams.length > 0 ? `${apiBaseUrl()}/v1/access-requests?${stringifiedParams}` : `${apiBaseUrl()}/v1/access-requests`
}

export const list = async (params?: ListParams, options?: Parameters<typeof apiFetchData>[1]): Promise<PageResponseAccessRequestSummary> => {

  return apiFetchData<PageResponseAccessRequestSummary>(getListUrl(params),
  {
    ...options,
    method: 'GET'


  }
);}





export const getListQueryKey = (params?: ListParams,) => {
    return [
    `${apiBaseUrl()}/v1/access-requests`, ...(params ? [params] : [])
    ] as const;
    }


export const getListQueryOptions = <TData = Awaited<ReturnType<typeof list>>, TError = ErrorType<unknown>>(params?: ListParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof list>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getListQueryKey(params);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof list>>> = ({ signal }) => list(params, { signal, ...requestOptions });





   return  { queryKey, queryFn, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof list>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ListQueryResult = NonNullable<Awaited<ReturnType<typeof list>>>
export type ListQueryError = ErrorType<unknown>


export function useList<TData = Awaited<ReturnType<typeof list>>, TError = ErrorType<unknown>>(
 params: undefined |  ListParams, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof list>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof list>>,
          TError,
          Awaited<ReturnType<typeof list>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useList<TData = Awaited<ReturnType<typeof list>>, TError = ErrorType<unknown>>(
 params?: ListParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof list>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof list>>,
          TError,
          Awaited<ReturnType<typeof list>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useList<TData = Awaited<ReturnType<typeof list>>, TError = ErrorType<unknown>>(
 params?: ListParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof list>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useList<TData = Awaited<ReturnType<typeof list>>, TError = ErrorType<unknown>>(
 params?: ListParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof list>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getListQueryOptions(params,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getSubmitUrl = () => {




  return `${apiBaseUrl()}/v1/access-requests`
}

export const submit = async (createAccessRequestRequest: CreateAccessRequestRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<CreateAccessRequestResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<CreateAccessRequestResponse>(getSubmitUrl(),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(createAccessRequestRequest)
  }
);}





export const getSubmitMutationKey = () => ['submit'] as const;

export const getSubmitMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof submit>>, TError,SubmitMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof submit>>, TError,SubmitMutationVariables, TContext> => {

const mutationKey = getSubmitMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof submit>>, SubmitMutationVariables> = (props) => {
          const {data} = props ?? {};

          return  submit(data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type SubmitMutationResult = NonNullable<Awaited<ReturnType<typeof submit>>>
    export type SubmitMutationBody = BodyType<CreateAccessRequestRequest>
    export type SubmitMutationError = ErrorType<unknown>
    export type SubmitMutationVariables = {data: BodyType<CreateAccessRequestRequest>}

    export const useSubmit = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof submit>>, TError,SubmitMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof submit>>,
        TError,
        SubmitMutationVariables,
        TContext
      > => {
      return useMutation(getSubmitMutationOptions(options), queryClient);
    }

export const getGetUrl = (id: string,) => {




  return `${apiBaseUrl()}/v1/access-requests/${id}`
}

export const get = async (id: string, options?: Parameters<typeof apiFetchData>[1]): Promise<AccessRequestDetail> => {

  return apiFetchData<AccessRequestDetail>(getGetUrl(id),
  {
    ...options,
    method: 'GET'


  }
);}





export const getGetQueryKey = (id: string,) => {
    return [
    `${apiBaseUrl()}/v1/access-requests/${id}`
    ] as const;
    }


export const getGetQueryOptions = <TData = Awaited<ReturnType<typeof get>>, TError = ErrorType<unknown>>(id: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof get>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getGetQueryKey(id);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof get>>> = ({ signal }) => get(id, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: id !== null && id !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof get>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type GetQueryResult = NonNullable<Awaited<ReturnType<typeof get>>>
export type GetQueryError = ErrorType<unknown>


export function useGet<TData = Awaited<ReturnType<typeof get>>, TError = ErrorType<unknown>>(
 id: string, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof get>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof get>>,
          TError,
          Awaited<ReturnType<typeof get>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useGet<TData = Awaited<ReturnType<typeof get>>, TError = ErrorType<unknown>>(
 id: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof get>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof get>>,
          TError,
          Awaited<ReturnType<typeof get>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useGet<TData = Awaited<ReturnType<typeof get>>, TError = ErrorType<unknown>>(
 id: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof get>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useGet<TData = Awaited<ReturnType<typeof get>>, TError = ErrorType<unknown>>(
 id: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof get>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getGetQueryOptions(id,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getUpdateUrl = (id: string,) => {




  return `${apiBaseUrl()}/v1/access-requests/${id}`
}

export const update = async (id: string,
    updateAccessRequestRequest: UpdateAccessRequestRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<AccessRequestDetail> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<AccessRequestDetail>(getUpdateUrl(id),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateAccessRequestRequest)
  }
);}





export const getUpdateMutationKey = () => ['update'] as const;

export const getUpdateMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof update>>, TError,UpdateMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof update>>, TError,UpdateMutationVariables, TContext> => {

const mutationKey = getUpdateMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof update>>, UpdateMutationVariables> = (props) => {
          const {id,data} = props ?? {};

          return  update(id,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateMutationResult = NonNullable<Awaited<ReturnType<typeof update>>>
    export type UpdateMutationBody = BodyType<UpdateAccessRequestRequest>
    export type UpdateMutationError = ErrorType<unknown>
    export type UpdateMutationVariables = {id: string;data: BodyType<UpdateAccessRequestRequest>}

    export const useUpdate = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof update>>, TError,UpdateMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof update>>,
        TError,
        UpdateMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateMutationOptions(options), queryClient);
    }

export const getApproveUrl = (id: string,) => {




  return `${apiBaseUrl()}/v1/access-requests/${id}/approve`
}

export const approve = async (id: string,
    approveAccessRequestRequest?: ApproveAccessRequestRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<AccessRequestDetail> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<AccessRequestDetail>(getApproveUrl(id),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(approveAccessRequestRequest)
  }
);}





export const getApproveMutationKey = () => ['approve'] as const;

export const getApproveMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof approve>>, TError,ApproveMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof approve>>, TError,ApproveMutationVariables, TContext> => {

const mutationKey = getApproveMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof approve>>, ApproveMutationVariables> = (props) => {
          const {id,data} = props ?? {};

          return  approve(id,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type ApproveMutationResult = NonNullable<Awaited<ReturnType<typeof approve>>>
    export type ApproveMutationBody = BodyType<ApproveAccessRequestRequest> | undefined
    export type ApproveMutationError = ErrorType<unknown>
    export type ApproveMutationVariables = {id: string;data?: BodyType<ApproveAccessRequestRequest>}

    export const useApprove = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof approve>>, TError,ApproveMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof approve>>,
        TError,
        ApproveMutationVariables,
        TContext
      > => {
      return useMutation(getApproveMutationOptions(options), queryClient);
    }

export const getRejectUrl = (id: string,) => {




  return `${apiBaseUrl()}/v1/access-requests/${id}/reject`
}

export const reject = async (id: string,
    rejectAccessRequestRequest: RejectAccessRequestRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<AccessRequestDetail> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<AccessRequestDetail>(getRejectUrl(id),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(rejectAccessRequestRequest)
  }
);}





export const getRejectMutationKey = () => ['reject'] as const;

export const getRejectMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof reject>>, TError,RejectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof reject>>, TError,RejectMutationVariables, TContext> => {

const mutationKey = getRejectMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof reject>>, RejectMutationVariables> = (props) => {
          const {id,data} = props ?? {};

          return  reject(id,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type RejectMutationResult = NonNullable<Awaited<ReturnType<typeof reject>>>
    export type RejectMutationBody = BodyType<RejectAccessRequestRequest>
    export type RejectMutationError = ErrorType<unknown>
    export type RejectMutationVariables = {id: string;data: BodyType<RejectAccessRequestRequest>}

    export const useReject = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof reject>>, TError,RejectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof reject>>,
        TError,
        RejectMutationVariables,
        TContext
      > => {
      return useMutation(getRejectMutationOptions(options), queryClient);
    }

export const getResendInvitationUrl = (id: string,) => {




  return `${apiBaseUrl()}/v1/access-requests/${id}/resend-invitation`
}

export const resendInvitation = async (id: string, options?: Parameters<typeof apiFetchData>[1]): Promise<AccessRequestDetail> => {

  return apiFetchData<AccessRequestDetail>(getResendInvitationUrl(id),
  {
    ...options,
    method: 'POST'


  }
);}





export const getResendInvitationMutationKey = () => ['resendInvitation'] as const;

export const getResendInvitationMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof resendInvitation>>, TError,ResendInvitationMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof resendInvitation>>, TError,ResendInvitationMutationVariables, TContext> => {

const mutationKey = getResendInvitationMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof resendInvitation>>, ResendInvitationMutationVariables> = (props) => {
          const {id} = props ?? {};

          return  resendInvitation(id,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type ResendInvitationMutationResult = NonNullable<Awaited<ReturnType<typeof resendInvitation>>>

    export type ResendInvitationMutationError = ErrorType<unknown>
    export type ResendInvitationMutationVariables = {id: string}

    export const useResendInvitation = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof resendInvitation>>, TError,ResendInvitationMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof resendInvitation>>,
        TError,
        ResendInvitationMutationVariables,
        TContext
      > => {
      return useMutation(getResendInvitationMutationOptions(options), queryClient);
    }

export const getGetCsrfTokenUrl = (params: GetCsrfTokenParams,) => {
  const normalizedParams = new URLSearchParams();
  const formObjectParameters = new Map<string, string>([["csrfToken","flatten"]]);

  Object.entries(params || {}).forEach(([key, value]) => {
    if (typeof value === 'object' && value !== null && !Array.isArray(value) && !(value instanceof Date) && formObjectParameters.has(key)) {
      const commaParts: string[] = [];
      Object.entries(value).forEach(([subKey, subValue]) => {
        const items = (Array.isArray(subValue) ? subValue : [subValue])
          .filter((v) => v !== undefined)
          .map((v) => v === null ? 'null' : v instanceof Date ? v.toISOString() : typeof v === 'object' ? JSON.stringify(v) : String(v));
        if (formObjectParameters.get(key) === 'flatten') {
          items.forEach((item) => normalizedParams.append(subKey, item));
        } else if (items.length > 0) {
          commaParts.push(subKey, ...items);
        }
      });
      if (commaParts.length > 0) {
        normalizedParams.append(key, commaParts.join(','));
      }
      return;
    }

    if (value !== undefined) {
      normalizedParams.append(key, value === null ? 'null' : String(value))
    }
  });

  const stringifiedParams = normalizedParams.toString();

  return stringifiedParams.length > 0 ? `${apiBaseUrl()}/v1/auth/csrf-token?${stringifiedParams}` : `${apiBaseUrl()}/v1/auth/csrf-token`
}

export const getCsrfToken = async (params: GetCsrfTokenParams, options?: Parameters<typeof apiFetchData>[1]): Promise<CsrfTokenResponse> => {

  return apiFetchData<CsrfTokenResponse>(getGetCsrfTokenUrl(params),
  {
    ...options,
    method: 'GET'


  }
);}





export const getGetCsrfTokenQueryKey = (params?: GetCsrfTokenParams,) => {
    return [
    `${apiBaseUrl()}/v1/auth/csrf-token`, ...(params ? [params] : [])
    ] as const;
    }


export const getGetCsrfTokenQueryOptions = <TData = Awaited<ReturnType<typeof getCsrfToken>>, TError = ErrorType<unknown>>(params: GetCsrfTokenParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof getCsrfToken>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getGetCsrfTokenQueryKey(params);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof getCsrfToken>>> = ({ signal }) => getCsrfToken(params, { signal, ...requestOptions });





   return  { queryKey, queryFn, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof getCsrfToken>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type GetCsrfTokenQueryResult = NonNullable<Awaited<ReturnType<typeof getCsrfToken>>>
export type GetCsrfTokenQueryError = ErrorType<unknown>


export function useGetCsrfToken<TData = Awaited<ReturnType<typeof getCsrfToken>>, TError = ErrorType<unknown>>(
 params: GetCsrfTokenParams, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof getCsrfToken>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof getCsrfToken>>,
          TError,
          Awaited<ReturnType<typeof getCsrfToken>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useGetCsrfToken<TData = Awaited<ReturnType<typeof getCsrfToken>>, TError = ErrorType<unknown>>(
 params: GetCsrfTokenParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof getCsrfToken>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof getCsrfToken>>,
          TError,
          Awaited<ReturnType<typeof getCsrfToken>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useGetCsrfToken<TData = Awaited<ReturnType<typeof getCsrfToken>>, TError = ErrorType<unknown>>(
 params: GetCsrfTokenParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof getCsrfToken>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useGetCsrfToken<TData = Awaited<ReturnType<typeof getCsrfToken>>, TError = ErrorType<unknown>>(
 params: GetCsrfTokenParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof getCsrfToken>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getGetCsrfTokenQueryOptions(params,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getEmailVerificationResendOtpUrl = () => {




  return `${apiBaseUrl()}/v1/auth/email-verification/otp`
}

export const emailVerificationResendOtp = async (emailOtpRequest: EmailOtpRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<void> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<void>(getEmailVerificationResendOtpUrl(),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(emailOtpRequest)
  }
);}





export const getEmailVerificationResendOtpMutationKey = () => ['emailVerificationResendOtp'] as const;

export const getEmailVerificationResendOtpMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof emailVerificationResendOtp>>, TError,EmailVerificationResendOtpMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof emailVerificationResendOtp>>, TError,EmailVerificationResendOtpMutationVariables, TContext> => {

const mutationKey = getEmailVerificationResendOtpMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof emailVerificationResendOtp>>, EmailVerificationResendOtpMutationVariables> = (props) => {
          const {data} = props ?? {};

          return  emailVerificationResendOtp(data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type EmailVerificationResendOtpMutationResult = NonNullable<Awaited<ReturnType<typeof emailVerificationResendOtp>>>
    export type EmailVerificationResendOtpMutationBody = BodyType<EmailOtpRequest>
    export type EmailVerificationResendOtpMutationError = ErrorType<unknown>
    export type EmailVerificationResendOtpMutationVariables = {data: BodyType<EmailOtpRequest>}

    export const useEmailVerificationResendOtp = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof emailVerificationResendOtp>>, TError,EmailVerificationResendOtpMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof emailVerificationResendOtp>>,
        TError,
        EmailVerificationResendOtpMutationVariables,
        TContext
      > => {
      return useMutation(getEmailVerificationResendOtpMutationOptions(options), queryClient);
    }

export const getEmailVerificationVerifyOtpUrl = () => {




  return `${apiBaseUrl()}/v1/auth/email-verification/verify`
}

export const emailVerificationVerifyOtp = async (verifyEmailRequest: VerifyEmailRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<void> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<void>(getEmailVerificationVerifyOtpUrl(),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(verifyEmailRequest)
  }
);}





export const getEmailVerificationVerifyOtpMutationKey = () => ['emailVerificationVerifyOtp'] as const;

export const getEmailVerificationVerifyOtpMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof emailVerificationVerifyOtp>>, TError,EmailVerificationVerifyOtpMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof emailVerificationVerifyOtp>>, TError,EmailVerificationVerifyOtpMutationVariables, TContext> => {

const mutationKey = getEmailVerificationVerifyOtpMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof emailVerificationVerifyOtp>>, EmailVerificationVerifyOtpMutationVariables> = (props) => {
          const {data} = props ?? {};

          return  emailVerificationVerifyOtp(data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type EmailVerificationVerifyOtpMutationResult = NonNullable<Awaited<ReturnType<typeof emailVerificationVerifyOtp>>>
    export type EmailVerificationVerifyOtpMutationBody = BodyType<VerifyEmailRequest>
    export type EmailVerificationVerifyOtpMutationError = ErrorType<unknown>
    export type EmailVerificationVerifyOtpMutationVariables = {data: BodyType<VerifyEmailRequest>}

    export const useEmailVerificationVerifyOtp = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof emailVerificationVerifyOtp>>, TError,EmailVerificationVerifyOtpMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof emailVerificationVerifyOtp>>,
        TError,
        EmailVerificationVerifyOtpMutationVariables,
        TContext
      > => {
      return useMutation(getEmailVerificationVerifyOtpMutationOptions(options), queryClient);
    }

export const getLogoutUrl = () => {




  return `${apiBaseUrl()}/v1/auth/logout`
}

export const logout = async ( options?: Parameters<typeof apiFetchData>[1]): Promise<void> => {

  return apiFetchData<void>(getLogoutUrl(),
  {
    ...options,
    method: 'POST'


  }
);}





export const getLogoutMutationKey = () => ['logout'] as const;

export const getLogoutMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof logout>>, TError,void, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof logout>>, TError,void, TContext> => {

const mutationKey = getLogoutMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof logout>>, void> = () => {


          return  logout(requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type LogoutMutationResult = NonNullable<Awaited<ReturnType<typeof logout>>>

    export type LogoutMutationError = ErrorType<unknown>


    export const useLogout = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof logout>>, TError,void, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof logout>>,
        TError,
        void,
        TContext
      > => {
      return useMutation(getLogoutMutationOptions(options), queryClient);
    }

export const getRequestOtpUrl = () => {




  return `${apiBaseUrl()}/v1/auth/otp`
}

export const requestOtp = async (otpRequest: OtpRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<void> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<void>(getRequestOtpUrl(),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(otpRequest)
  }
);}





export const getRequestOtpMutationKey = () => ['requestOtp'] as const;

export const getRequestOtpMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof requestOtp>>, TError,RequestOtpMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof requestOtp>>, TError,RequestOtpMutationVariables, TContext> => {

const mutationKey = getRequestOtpMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof requestOtp>>, RequestOtpMutationVariables> = (props) => {
          const {data} = props ?? {};

          return  requestOtp(data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type RequestOtpMutationResult = NonNullable<Awaited<ReturnType<typeof requestOtp>>>
    export type RequestOtpMutationBody = BodyType<OtpRequest>
    export type RequestOtpMutationError = ErrorType<unknown>
    export type RequestOtpMutationVariables = {data: BodyType<OtpRequest>}

    export const useRequestOtp = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof requestOtp>>, TError,RequestOtpMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof requestOtp>>,
        TError,
        RequestOtpMutationVariables,
        TContext
      > => {
      return useMutation(getRequestOtpMutationOptions(options), queryClient);
    }

export const getVerifyOtpUrl = () => {




  return `${apiBaseUrl()}/v1/auth/verify-otp`
}

export const verifyOtp = async (verifyOtpRequest: VerifyOtpRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<void> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<void>(getVerifyOtpUrl(),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(verifyOtpRequest)
  }
);}





export const getVerifyOtpMutationKey = () => ['verifyOtp'] as const;

export const getVerifyOtpMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof verifyOtp>>, TError,VerifyOtpMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof verifyOtp>>, TError,VerifyOtpMutationVariables, TContext> => {

const mutationKey = getVerifyOtpMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof verifyOtp>>, VerifyOtpMutationVariables> = (props) => {
          const {data} = props ?? {};

          return  verifyOtp(data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type VerifyOtpMutationResult = NonNullable<Awaited<ReturnType<typeof verifyOtp>>>
    export type VerifyOtpMutationBody = BodyType<VerifyOtpRequest>
    export type VerifyOtpMutationError = ErrorType<unknown>
    export type VerifyOtpMutationVariables = {data: BodyType<VerifyOtpRequest>}

    export const useVerifyOtp = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof verifyOtp>>, TError,VerifyOtpMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof verifyOtp>>,
        TError,
        VerifyOtpMutationVariables,
        TContext
      > => {
      return useMutation(getVerifyOtpMutationOptions(options), queryClient);
    }

export const getListProgramClassesUrl = (institution: string,
    program: string,
    params?: ListProgramClassesParams,) => {
  const normalizedParams = new URLSearchParams();

  Object.entries(params || {}).forEach(([key, value]) => {
    const explodeParameters = ["sort"];

    if (Array.isArray(value) && explodeParameters.includes(key)) {
      value.forEach((v) => {
        normalizedParams.append(key, v === null ? 'null' : String(v));
      });
      return;
    }

    if (value !== undefined) {
      normalizedParams.append(key, value === null ? 'null' : String(value))
    }
  });

  const stringifiedParams = normalizedParams.toString();

  return stringifiedParams.length > 0 ? `${apiBaseUrl()}/v1/classes/${institution}/${program}?${stringifiedParams}` : `${apiBaseUrl()}/v1/classes/${institution}/${program}`
}

/**
 * List classes in a program
 */
export const listProgramClasses = async (institution: string,
    program: string,
    params?: ListProgramClassesParams, options?: Parameters<typeof apiFetchData>[1]): Promise<PageResponseProgramClassResponse> => {

  return apiFetchData<PageResponseProgramClassResponse>(getListProgramClassesUrl(institution,program,params),
  {
    ...options,
    method: 'GET'


  }
);}





export const getListProgramClassesQueryKey = (institution: string,
    program: string,
    params?: ListProgramClassesParams,) => {
    return [
    `${apiBaseUrl()}/v1/classes/${institution}/${program}`, ...(params ? [params] : [])
    ] as const;
    }


export const getListProgramClassesQueryOptions = <TData = Awaited<ReturnType<typeof listProgramClasses>>, TError = ErrorType<unknown>>(institution: string,
    program: string,
    params?: ListProgramClassesParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listProgramClasses>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getListProgramClassesQueryKey(institution,program,params);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof listProgramClasses>>> = ({ signal }) => listProgramClasses(institution,program,params, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined && program !== null && program !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof listProgramClasses>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ListProgramClassesQueryResult = NonNullable<Awaited<ReturnType<typeof listProgramClasses>>>
export type ListProgramClassesQueryError = ErrorType<unknown>


export function useListProgramClasses<TData = Awaited<ReturnType<typeof listProgramClasses>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    params: undefined |  ListProgramClassesParams, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof listProgramClasses>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof listProgramClasses>>,
          TError,
          Awaited<ReturnType<typeof listProgramClasses>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListProgramClasses<TData = Awaited<ReturnType<typeof listProgramClasses>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    params?: ListProgramClassesParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listProgramClasses>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof listProgramClasses>>,
          TError,
          Awaited<ReturnType<typeof listProgramClasses>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListProgramClasses<TData = Awaited<ReturnType<typeof listProgramClasses>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    params?: ListProgramClassesParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listProgramClasses>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useListProgramClasses<TData = Awaited<ReturnType<typeof listProgramClasses>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    params?: ListProgramClassesParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listProgramClasses>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getListProgramClassesQueryOptions(institution,program,params,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getCreateProgramClassUrl = (institution: string,
    program: string,) => {




  return `${apiBaseUrl()}/v1/classes/${institution}/${program}`
}

/**
 * Create a class in a program
 */
export const createProgramClass = async (institution: string,
    program: string,
    createProgramClassRequest: CreateProgramClassRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<CreateProgramClassResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<CreateProgramClassResponse>(getCreateProgramClassUrl(institution,program),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(createProgramClassRequest)
  }
);}





export const getCreateProgramClassMutationKey = () => ['createProgramClass'] as const;

export const getCreateProgramClassMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createProgramClass>>, TError,CreateProgramClassMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof createProgramClass>>, TError,CreateProgramClassMutationVariables, TContext> => {

const mutationKey = getCreateProgramClassMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof createProgramClass>>, CreateProgramClassMutationVariables> = (props) => {
          const {institution,program,data} = props ?? {};

          return  createProgramClass(institution,program,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type CreateProgramClassMutationResult = NonNullable<Awaited<ReturnType<typeof createProgramClass>>>
    export type CreateProgramClassMutationBody = BodyType<CreateProgramClassRequest>
    export type CreateProgramClassMutationError = ErrorType<unknown>
    export type CreateProgramClassMutationVariables = {institution: string;program: string;data: BodyType<CreateProgramClassRequest>}

    export const useCreateProgramClass = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createProgramClass>>, TError,CreateProgramClassMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof createProgramClass>>,
        TError,
        CreateProgramClassMutationVariables,
        TContext
      > => {
      return useMutation(getCreateProgramClassMutationOptions(options), queryClient);
    }

export const getCheckAliasUrl = (institution: string,
    program: string,) => {




  return `${apiBaseUrl()}/v1/classes/${institution}/${program}/aliases/check`
}

/**
 * Check whether a class alias is available in the program
 */
export const checkAlias = async (institution: string,
    program: string,
    programClassAliasAvailabilityRequest: ProgramClassAliasAvailabilityRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<ProgramClassAliasAvailabilityResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<ProgramClassAliasAvailabilityResponse>(getCheckAliasUrl(institution,program),
  {
    ...options,
    method: 'GET',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(programClassAliasAvailabilityRequest)
  }
);}





export const getCheckAliasQueryKey = (institution: string,
    program: string,
    programClassAliasAvailabilityRequest?: BodyType<ProgramClassAliasAvailabilityRequest>,) => {
    return [
    `${apiBaseUrl()}/v1/classes/${institution}/${program}/aliases/check`, programClassAliasAvailabilityRequest
    ] as const;
    }


export const getCheckAliasQueryOptions = <TData = Awaited<ReturnType<typeof checkAlias>>, TError = ErrorType<unknown>>(institution: string,
    program: string,
    programClassAliasAvailabilityRequest: BodyType<ProgramClassAliasAvailabilityRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkAlias>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getCheckAliasQueryKey(institution,program,programClassAliasAvailabilityRequest);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof checkAlias>>> = ({ signal }) => checkAlias(institution,program,programClassAliasAvailabilityRequest, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined && program !== null && program !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof checkAlias>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type CheckAliasQueryResult = NonNullable<Awaited<ReturnType<typeof checkAlias>>>
export type CheckAliasQueryError = ErrorType<unknown>


export function useCheckAlias<TData = Awaited<ReturnType<typeof checkAlias>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    programClassAliasAvailabilityRequest: BodyType<ProgramClassAliasAvailabilityRequest>, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkAlias>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof checkAlias>>,
          TError,
          Awaited<ReturnType<typeof checkAlias>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useCheckAlias<TData = Awaited<ReturnType<typeof checkAlias>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    programClassAliasAvailabilityRequest: BodyType<ProgramClassAliasAvailabilityRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkAlias>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof checkAlias>>,
          TError,
          Awaited<ReturnType<typeof checkAlias>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useCheckAlias<TData = Awaited<ReturnType<typeof checkAlias>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    programClassAliasAvailabilityRequest: BodyType<ProgramClassAliasAvailabilityRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkAlias>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useCheckAlias<TData = Awaited<ReturnType<typeof checkAlias>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    programClassAliasAvailabilityRequest: BodyType<ProgramClassAliasAvailabilityRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkAlias>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getCheckAliasQueryOptions(institution,program,programClassAliasAvailabilityRequest,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getShowProgramClassUrl = (institution: string,
    program: string,
    _class: string,) => {




  return `${apiBaseUrl()}/v1/classes/${institution}/${program}/${_class}`
}

/**
 * Get a program class
 */
export const showProgramClass = async (institution: string,
    program: string,
    _class: string, options?: Parameters<typeof apiFetchData>[1]): Promise<ProgramClassResponse> => {

  return apiFetchData<ProgramClassResponse>(getShowProgramClassUrl(institution,program,_class),
  {
    ...options,
    method: 'GET'


  }
);}





export const getShowProgramClassQueryKey = (institution: string,
    program: string,
    _class: string,) => {
    return [
    `${apiBaseUrl()}/v1/classes/${institution}/${program}/${_class}`
    ] as const;
    }


export const getShowProgramClassQueryOptions = <TData = Awaited<ReturnType<typeof showProgramClass>>, TError = ErrorType<unknown>>(institution: string,
    program: string,
    _class: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showProgramClass>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getShowProgramClassQueryKey(institution,program,_class);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof showProgramClass>>> = ({ signal }) => showProgramClass(institution,program,_class, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined && program !== null && program !== undefined && _class !== null && _class !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof showProgramClass>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ShowProgramClassQueryResult = NonNullable<Awaited<ReturnType<typeof showProgramClass>>>
export type ShowProgramClassQueryError = ErrorType<unknown>


export function useShowProgramClass<TData = Awaited<ReturnType<typeof showProgramClass>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    _class: string, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof showProgramClass>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof showProgramClass>>,
          TError,
          Awaited<ReturnType<typeof showProgramClass>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useShowProgramClass<TData = Awaited<ReturnType<typeof showProgramClass>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    _class: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showProgramClass>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof showProgramClass>>,
          TError,
          Awaited<ReturnType<typeof showProgramClass>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useShowProgramClass<TData = Awaited<ReturnType<typeof showProgramClass>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    _class: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showProgramClass>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useShowProgramClass<TData = Awaited<ReturnType<typeof showProgramClass>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    _class: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showProgramClass>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getShowProgramClassQueryOptions(institution,program,_class,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getUpdateProgramClassNameUrl = (institution: string,
    program: string,
    _class: string,) => {




  return `${apiBaseUrl()}/v1/classes/${institution}/${program}/${_class}`
}

/**
 * Update a program class name
 */
export const updateProgramClassName = async (institution: string,
    program: string,
    _class: string,
    updateProgramClassNameRequest: UpdateProgramClassNameRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<UpdateProgramClassNameResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<UpdateProgramClassNameResponse>(getUpdateProgramClassNameUrl(institution,program,_class),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateProgramClassNameRequest)
  }
);}





export const getUpdateProgramClassNameMutationKey = () => ['updateProgramClassName'] as const;

export const getUpdateProgramClassNameMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateProgramClassName>>, TError,UpdateProgramClassNameMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof updateProgramClassName>>, TError,UpdateProgramClassNameMutationVariables, TContext> => {

const mutationKey = getUpdateProgramClassNameMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof updateProgramClassName>>, UpdateProgramClassNameMutationVariables> = (props) => {
          const {institution,program,_class,data} = props ?? {};

          return  updateProgramClassName(institution,program,_class,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateProgramClassNameMutationResult = NonNullable<Awaited<ReturnType<typeof updateProgramClassName>>>
    export type UpdateProgramClassNameMutationBody = BodyType<UpdateProgramClassNameRequest>
    export type UpdateProgramClassNameMutationError = ErrorType<unknown>
    export type UpdateProgramClassNameMutationVariables = {institution: string;program: string;_class: string;data: BodyType<UpdateProgramClassNameRequest>}

    export const useUpdateProgramClassName = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateProgramClassName>>, TError,UpdateProgramClassNameMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof updateProgramClassName>>,
        TError,
        UpdateProgramClassNameMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateProgramClassNameMutationOptions(options), queryClient);
    }

export const getUpdateProgramClassAliasUrl = (institution: string,
    program: string,
    _class: string,) => {




  return `${apiBaseUrl()}/v1/classes/${institution}/${program}/${_class}/alias`
}

/**
 * Update a program class alias
 */
export const updateProgramClassAlias = async (institution: string,
    program: string,
    _class: string,
    updateProgramClassAliasRequest: UpdateProgramClassAliasRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<UpdateProgramClassAliasResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<UpdateProgramClassAliasResponse>(getUpdateProgramClassAliasUrl(institution,program,_class),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateProgramClassAliasRequest)
  }
);}





export const getUpdateProgramClassAliasMutationKey = () => ['updateProgramClassAlias'] as const;

export const getUpdateProgramClassAliasMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateProgramClassAlias>>, TError,UpdateProgramClassAliasMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof updateProgramClassAlias>>, TError,UpdateProgramClassAliasMutationVariables, TContext> => {

const mutationKey = getUpdateProgramClassAliasMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof updateProgramClassAlias>>, UpdateProgramClassAliasMutationVariables> = (props) => {
          const {institution,program,_class,data} = props ?? {};

          return  updateProgramClassAlias(institution,program,_class,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateProgramClassAliasMutationResult = NonNullable<Awaited<ReturnType<typeof updateProgramClassAlias>>>
    export type UpdateProgramClassAliasMutationBody = BodyType<UpdateProgramClassAliasRequest>
    export type UpdateProgramClassAliasMutationError = ErrorType<unknown>
    export type UpdateProgramClassAliasMutationVariables = {institution: string;program: string;_class: string;data: BodyType<UpdateProgramClassAliasRequest>}

    export const useUpdateProgramClassAlias = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateProgramClassAlias>>, TError,UpdateProgramClassAliasMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof updateProgramClassAlias>>,
        TError,
        UpdateProgramClassAliasMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateProgramClassAliasMutationOptions(options), queryClient);
    }

export const getListFacultyUrl = (institution: string,
    params: ListFacultyParams,) => {
  const normalizedParams = new URLSearchParams();
  const formObjectParameters = new Map<string, string>([["pageable","flatten"]]);

  Object.entries(params || {}).forEach(([key, value]) => {
    if (typeof value === 'object' && value !== null && !Array.isArray(value) && !(value instanceof Date) && formObjectParameters.has(key)) {
      const commaParts: string[] = [];
      Object.entries(value).forEach(([subKey, subValue]) => {
        const items = (Array.isArray(subValue) ? subValue : [subValue])
          .filter((v) => v !== undefined)
          .map((v) => v === null ? 'null' : v instanceof Date ? v.toISOString() : typeof v === 'object' ? JSON.stringify(v) : String(v));
        if (formObjectParameters.get(key) === 'flatten') {
          items.forEach((item) => normalizedParams.append(subKey, item));
        } else if (items.length > 0) {
          commaParts.push(subKey, ...items);
        }
      });
      if (commaParts.length > 0) {
        normalizedParams.append(key, commaParts.join(','));
      }
      return;
    }

    if (value !== undefined) {
      normalizedParams.append(key, value === null ? 'null' : String(value))
    }
  });

  const stringifiedParams = normalizedParams.toString();

  return stringifiedParams.length > 0 ? `${apiBaseUrl()}/v1/faculty/${institution}?${stringifiedParams}` : `${apiBaseUrl()}/v1/faculty/${institution}`
}

export const listFaculty = async (institution: string,
    params: ListFacultyParams, options?: Parameters<typeof apiFetchData>[1]): Promise<PageResponseFacultyResponse> => {

  return apiFetchData<PageResponseFacultyResponse>(getListFacultyUrl(institution,params),
  {
    ...options,
    method: 'GET'


  }
);}





export const getListFacultyQueryKey = (institution: string,
    params?: ListFacultyParams,) => {
    return [
    `${apiBaseUrl()}/v1/faculty/${institution}`, ...(params ? [params] : [])
    ] as const;
    }


export const getListFacultyQueryOptions = <TData = Awaited<ReturnType<typeof listFaculty>>, TError = ErrorType<unknown>>(institution: string,
    params: ListFacultyParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listFaculty>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getListFacultyQueryKey(institution,params);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof listFaculty>>> = ({ signal }) => listFaculty(institution,params, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof listFaculty>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ListFacultyQueryResult = NonNullable<Awaited<ReturnType<typeof listFaculty>>>
export type ListFacultyQueryError = ErrorType<unknown>


export function useListFaculty<TData = Awaited<ReturnType<typeof listFaculty>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListFacultyParams, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof listFaculty>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof listFaculty>>,
          TError,
          Awaited<ReturnType<typeof listFaculty>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListFaculty<TData = Awaited<ReturnType<typeof listFaculty>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListFacultyParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listFaculty>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof listFaculty>>,
          TError,
          Awaited<ReturnType<typeof listFaculty>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListFaculty<TData = Awaited<ReturnType<typeof listFaculty>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListFacultyParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listFaculty>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useListFaculty<TData = Awaited<ReturnType<typeof listFaculty>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListFacultyParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listFaculty>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getListFacultyQueryOptions(institution,params,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getCreateFacultyUrl = (institution: string,) => {




  return `${apiBaseUrl()}/v1/faculty/${institution}`
}

export const createFaculty = async (institution: string,
    createFacultyRequest: CreateFacultyRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<CreateFacultyResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<CreateFacultyResponse>(getCreateFacultyUrl(institution),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(createFacultyRequest)
  }
);}





export const getCreateFacultyMutationKey = () => ['createFaculty'] as const;

export const getCreateFacultyMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createFaculty>>, TError,CreateFacultyMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof createFaculty>>, TError,CreateFacultyMutationVariables, TContext> => {

const mutationKey = getCreateFacultyMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof createFaculty>>, CreateFacultyMutationVariables> = (props) => {
          const {institution,data} = props ?? {};

          return  createFaculty(institution,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type CreateFacultyMutationResult = NonNullable<Awaited<ReturnType<typeof createFaculty>>>
    export type CreateFacultyMutationBody = BodyType<CreateFacultyRequest>
    export type CreateFacultyMutationError = ErrorType<unknown>
    export type CreateFacultyMutationVariables = {institution: string;data: BodyType<CreateFacultyRequest>}

    export const useCreateFaculty = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createFaculty>>, TError,CreateFacultyMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof createFaculty>>,
        TError,
        CreateFacultyMutationVariables,
        TContext
      > => {
      return useMutation(getCreateFacultyMutationOptions(options), queryClient);
    }

export const getCheckEmailUrl = (institution: string,) => {




  return `${apiBaseUrl()}/v1/faculty/${institution}/email/check`
}

export const checkEmail = async (institution: string,
    checkEmailRequest: CheckEmailRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<FacultyAvailabilityResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<FacultyAvailabilityResponse>(getCheckEmailUrl(institution),
  {
    ...options,
    method: 'GET',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(checkEmailRequest)
  }
);}





export const getCheckEmailQueryKey = (institution: string,
    checkEmailRequest?: BodyType<CheckEmailRequest>,) => {
    return [
    `${apiBaseUrl()}/v1/faculty/${institution}/email/check`, checkEmailRequest
    ] as const;
    }


export const getCheckEmailQueryOptions = <TData = Awaited<ReturnType<typeof checkEmail>>, TError = ErrorType<unknown>>(institution: string,
    checkEmailRequest: BodyType<CheckEmailRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkEmail>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getCheckEmailQueryKey(institution,checkEmailRequest);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof checkEmail>>> = ({ signal }) => checkEmail(institution,checkEmailRequest, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof checkEmail>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type CheckEmailQueryResult = NonNullable<Awaited<ReturnType<typeof checkEmail>>>
export type CheckEmailQueryError = ErrorType<unknown>


export function useCheckEmail<TData = Awaited<ReturnType<typeof checkEmail>>, TError = ErrorType<unknown>>(
 institution: string,
    checkEmailRequest: BodyType<CheckEmailRequest>, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkEmail>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof checkEmail>>,
          TError,
          Awaited<ReturnType<typeof checkEmail>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useCheckEmail<TData = Awaited<ReturnType<typeof checkEmail>>, TError = ErrorType<unknown>>(
 institution: string,
    checkEmailRequest: BodyType<CheckEmailRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkEmail>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof checkEmail>>,
          TError,
          Awaited<ReturnType<typeof checkEmail>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useCheckEmail<TData = Awaited<ReturnType<typeof checkEmail>>, TError = ErrorType<unknown>>(
 institution: string,
    checkEmailRequest: BodyType<CheckEmailRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkEmail>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useCheckEmail<TData = Awaited<ReturnType<typeof checkEmail>>, TError = ErrorType<unknown>>(
 institution: string,
    checkEmailRequest: BodyType<CheckEmailRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkEmail>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getCheckEmailQueryOptions(institution,checkEmailRequest,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getListInactiveFacultyUrl = (institution: string,
    params: ListInactiveFacultyParams,) => {
  const normalizedParams = new URLSearchParams();
  const formObjectParameters = new Map<string, string>([["pageable","flatten"]]);

  Object.entries(params || {}).forEach(([key, value]) => {
    if (typeof value === 'object' && value !== null && !Array.isArray(value) && !(value instanceof Date) && formObjectParameters.has(key)) {
      const commaParts: string[] = [];
      Object.entries(value).forEach(([subKey, subValue]) => {
        const items = (Array.isArray(subValue) ? subValue : [subValue])
          .filter((v) => v !== undefined)
          .map((v) => v === null ? 'null' : v instanceof Date ? v.toISOString() : typeof v === 'object' ? JSON.stringify(v) : String(v));
        if (formObjectParameters.get(key) === 'flatten') {
          items.forEach((item) => normalizedParams.append(subKey, item));
        } else if (items.length > 0) {
          commaParts.push(subKey, ...items);
        }
      });
      if (commaParts.length > 0) {
        normalizedParams.append(key, commaParts.join(','));
      }
      return;
    }

    if (value !== undefined) {
      normalizedParams.append(key, value === null ? 'null' : String(value))
    }
  });

  const stringifiedParams = normalizedParams.toString();

  return stringifiedParams.length > 0 ? `${apiBaseUrl()}/v1/faculty/${institution}/inactive?${stringifiedParams}` : `${apiBaseUrl()}/v1/faculty/${institution}/inactive`
}

export const listInactiveFaculty = async (institution: string,
    params: ListInactiveFacultyParams, options?: Parameters<typeof apiFetchData>[1]): Promise<PageResponseFacultyResponse> => {

  return apiFetchData<PageResponseFacultyResponse>(getListInactiveFacultyUrl(institution,params),
  {
    ...options,
    method: 'GET'


  }
);}





export const getListInactiveFacultyQueryKey = (institution: string,
    params?: ListInactiveFacultyParams,) => {
    return [
    `${apiBaseUrl()}/v1/faculty/${institution}/inactive`, ...(params ? [params] : [])
    ] as const;
    }


export const getListInactiveFacultyQueryOptions = <TData = Awaited<ReturnType<typeof listInactiveFaculty>>, TError = ErrorType<unknown>>(institution: string,
    params: ListInactiveFacultyParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listInactiveFaculty>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getListInactiveFacultyQueryKey(institution,params);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof listInactiveFaculty>>> = ({ signal }) => listInactiveFaculty(institution,params, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof listInactiveFaculty>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ListInactiveFacultyQueryResult = NonNullable<Awaited<ReturnType<typeof listInactiveFaculty>>>
export type ListInactiveFacultyQueryError = ErrorType<unknown>


export function useListInactiveFaculty<TData = Awaited<ReturnType<typeof listInactiveFaculty>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListInactiveFacultyParams, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof listInactiveFaculty>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof listInactiveFaculty>>,
          TError,
          Awaited<ReturnType<typeof listInactiveFaculty>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListInactiveFaculty<TData = Awaited<ReturnType<typeof listInactiveFaculty>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListInactiveFacultyParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listInactiveFaculty>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof listInactiveFaculty>>,
          TError,
          Awaited<ReturnType<typeof listInactiveFaculty>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListInactiveFaculty<TData = Awaited<ReturnType<typeof listInactiveFaculty>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListInactiveFacultyParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listInactiveFaculty>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useListInactiveFaculty<TData = Awaited<ReturnType<typeof listInactiveFaculty>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListInactiveFacultyParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listInactiveFaculty>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getListInactiveFacultyQueryOptions(institution,params,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getCheckPrimaryPhoneNumberUrl = (institution: string,) => {




  return `${apiBaseUrl()}/v1/faculty/${institution}/primary-phone-number/check`
}

export const checkPrimaryPhoneNumber = async (institution: string,
    checkPrimaryPhoneNumberRequest: CheckPrimaryPhoneNumberRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<FacultyAvailabilityResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<FacultyAvailabilityResponse>(getCheckPrimaryPhoneNumberUrl(institution),
  {
    ...options,
    method: 'GET',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(checkPrimaryPhoneNumberRequest)
  }
);}





export const getCheckPrimaryPhoneNumberQueryKey = (institution: string,
    checkPrimaryPhoneNumberRequest?: BodyType<CheckPrimaryPhoneNumberRequest>,) => {
    return [
    `${apiBaseUrl()}/v1/faculty/${institution}/primary-phone-number/check`, checkPrimaryPhoneNumberRequest
    ] as const;
    }


export const getCheckPrimaryPhoneNumberQueryOptions = <TData = Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>, TError = ErrorType<unknown>>(institution: string,
    checkPrimaryPhoneNumberRequest: BodyType<CheckPrimaryPhoneNumberRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getCheckPrimaryPhoneNumberQueryKey(institution,checkPrimaryPhoneNumberRequest);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>> = ({ signal }) => checkPrimaryPhoneNumber(institution,checkPrimaryPhoneNumberRequest, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type CheckPrimaryPhoneNumberQueryResult = NonNullable<Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>>
export type CheckPrimaryPhoneNumberQueryError = ErrorType<unknown>


export function useCheckPrimaryPhoneNumber<TData = Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>, TError = ErrorType<unknown>>(
 institution: string,
    checkPrimaryPhoneNumberRequest: BodyType<CheckPrimaryPhoneNumberRequest>, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>,
          TError,
          Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useCheckPrimaryPhoneNumber<TData = Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>, TError = ErrorType<unknown>>(
 institution: string,
    checkPrimaryPhoneNumberRequest: BodyType<CheckPrimaryPhoneNumberRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>,
          TError,
          Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useCheckPrimaryPhoneNumber<TData = Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>, TError = ErrorType<unknown>>(
 institution: string,
    checkPrimaryPhoneNumberRequest: BodyType<CheckPrimaryPhoneNumberRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useCheckPrimaryPhoneNumber<TData = Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>, TError = ErrorType<unknown>>(
 institution: string,
    checkPrimaryPhoneNumberRequest: BodyType<CheckPrimaryPhoneNumberRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkPrimaryPhoneNumber>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getCheckPrimaryPhoneNumberQueryOptions(institution,checkPrimaryPhoneNumberRequest,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getCheckStaffIdUrl = (institution: string,) => {




  return `${apiBaseUrl()}/v1/faculty/${institution}/staff-id/check`
}

export const checkStaffId = async (institution: string,
    checkStaffIdRequest: CheckStaffIdRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<FacultyAvailabilityResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<FacultyAvailabilityResponse>(getCheckStaffIdUrl(institution),
  {
    ...options,
    method: 'GET',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(checkStaffIdRequest)
  }
);}





export const getCheckStaffIdQueryKey = (institution: string,
    checkStaffIdRequest?: BodyType<CheckStaffIdRequest>,) => {
    return [
    `${apiBaseUrl()}/v1/faculty/${institution}/staff-id/check`, checkStaffIdRequest
    ] as const;
    }


export const getCheckStaffIdQueryOptions = <TData = Awaited<ReturnType<typeof checkStaffId>>, TError = ErrorType<unknown>>(institution: string,
    checkStaffIdRequest: BodyType<CheckStaffIdRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkStaffId>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getCheckStaffIdQueryKey(institution,checkStaffIdRequest);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof checkStaffId>>> = ({ signal }) => checkStaffId(institution,checkStaffIdRequest, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof checkStaffId>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type CheckStaffIdQueryResult = NonNullable<Awaited<ReturnType<typeof checkStaffId>>>
export type CheckStaffIdQueryError = ErrorType<unknown>


export function useCheckStaffId<TData = Awaited<ReturnType<typeof checkStaffId>>, TError = ErrorType<unknown>>(
 institution: string,
    checkStaffIdRequest: BodyType<CheckStaffIdRequest>, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkStaffId>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof checkStaffId>>,
          TError,
          Awaited<ReturnType<typeof checkStaffId>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useCheckStaffId<TData = Awaited<ReturnType<typeof checkStaffId>>, TError = ErrorType<unknown>>(
 institution: string,
    checkStaffIdRequest: BodyType<CheckStaffIdRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkStaffId>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof checkStaffId>>,
          TError,
          Awaited<ReturnType<typeof checkStaffId>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useCheckStaffId<TData = Awaited<ReturnType<typeof checkStaffId>>, TError = ErrorType<unknown>>(
 institution: string,
    checkStaffIdRequest: BodyType<CheckStaffIdRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkStaffId>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useCheckStaffId<TData = Awaited<ReturnType<typeof checkStaffId>>, TError = ErrorType<unknown>>(
 institution: string,
    checkStaffIdRequest: BodyType<CheckStaffIdRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkStaffId>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getCheckStaffIdQueryOptions(institution,checkStaffIdRequest,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getShowFacultyUrl = (institution: string,
    staff: string,) => {




  return `${apiBaseUrl()}/v1/faculty/${institution}/${staff}`
}

export const showFaculty = async (institution: string,
    staff: string, options?: Parameters<typeof apiFetchData>[1]): Promise<FacultyResponse> => {

  return apiFetchData<FacultyResponse>(getShowFacultyUrl(institution,staff),
  {
    ...options,
    method: 'GET'


  }
);}





export const getShowFacultyQueryKey = (institution: string,
    staff: string,) => {
    return [
    `${apiBaseUrl()}/v1/faculty/${institution}/${staff}`
    ] as const;
    }


export const getShowFacultyQueryOptions = <TData = Awaited<ReturnType<typeof showFaculty>>, TError = ErrorType<unknown>>(institution: string,
    staff: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showFaculty>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getShowFacultyQueryKey(institution,staff);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof showFaculty>>> = ({ signal }) => showFaculty(institution,staff, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined && staff !== null && staff !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof showFaculty>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ShowFacultyQueryResult = NonNullable<Awaited<ReturnType<typeof showFaculty>>>
export type ShowFacultyQueryError = ErrorType<unknown>


export function useShowFaculty<TData = Awaited<ReturnType<typeof showFaculty>>, TError = ErrorType<unknown>>(
 institution: string,
    staff: string, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof showFaculty>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof showFaculty>>,
          TError,
          Awaited<ReturnType<typeof showFaculty>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useShowFaculty<TData = Awaited<ReturnType<typeof showFaculty>>, TError = ErrorType<unknown>>(
 institution: string,
    staff: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showFaculty>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof showFaculty>>,
          TError,
          Awaited<ReturnType<typeof showFaculty>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useShowFaculty<TData = Awaited<ReturnType<typeof showFaculty>>, TError = ErrorType<unknown>>(
 institution: string,
    staff: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showFaculty>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useShowFaculty<TData = Awaited<ReturnType<typeof showFaculty>>, TError = ErrorType<unknown>>(
 institution: string,
    staff: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showFaculty>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getShowFacultyQueryOptions(institution,staff,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getUpdateFacultyUrl = (institution: string,
    staff: string,) => {




  return `${apiBaseUrl()}/v1/faculty/${institution}/${staff}`
}

export const updateFaculty = async (institution: string,
    staff: string,
    updateFacultyRequest: UpdateFacultyRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<FacultyResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<FacultyResponse>(getUpdateFacultyUrl(institution,staff),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateFacultyRequest)
  }
);}





export const getUpdateFacultyMutationKey = () => ['updateFaculty'] as const;

export const getUpdateFacultyMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateFaculty>>, TError,UpdateFacultyMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof updateFaculty>>, TError,UpdateFacultyMutationVariables, TContext> => {

const mutationKey = getUpdateFacultyMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof updateFaculty>>, UpdateFacultyMutationVariables> = (props) => {
          const {institution,staff,data} = props ?? {};

          return  updateFaculty(institution,staff,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateFacultyMutationResult = NonNullable<Awaited<ReturnType<typeof updateFaculty>>>
    export type UpdateFacultyMutationBody = BodyType<UpdateFacultyRequest>
    export type UpdateFacultyMutationError = ErrorType<unknown>
    export type UpdateFacultyMutationVariables = {institution: string;staff: string;data: BodyType<UpdateFacultyRequest>}

    export const useUpdateFaculty = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateFaculty>>, TError,UpdateFacultyMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof updateFaculty>>,
        TError,
        UpdateFacultyMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateFacultyMutationOptions(options), queryClient);
    }

export const getActivateStaffUrl = (institution: string,
    staff: string,) => {




  return `${apiBaseUrl()}/v1/faculty/${institution}/${staff}/activate`
}

export const activateStaff = async (institution: string,
    staff: string, options?: Parameters<typeof apiFetchData>[1]): Promise<ActivateFacultyResponse> => {

  return apiFetchData<ActivateFacultyResponse>(getActivateStaffUrl(institution,staff),
  {
    ...options,
    method: 'PATCH'


  }
);}





export const getActivateStaffMutationKey = () => ['activateStaff'] as const;

export const getActivateStaffMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof activateStaff>>, TError,ActivateStaffMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof activateStaff>>, TError,ActivateStaffMutationVariables, TContext> => {

const mutationKey = getActivateStaffMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof activateStaff>>, ActivateStaffMutationVariables> = (props) => {
          const {institution,staff} = props ?? {};

          return  activateStaff(institution,staff,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type ActivateStaffMutationResult = NonNullable<Awaited<ReturnType<typeof activateStaff>>>

    export type ActivateStaffMutationError = ErrorType<unknown>
    export type ActivateStaffMutationVariables = {institution: string;staff: string}

    export const useActivateStaff = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof activateStaff>>, TError,ActivateStaffMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof activateStaff>>,
        TError,
        ActivateStaffMutationVariables,
        TContext
      > => {
      return useMutation(getActivateStaffMutationOptions(options), queryClient);
    }

export const getDeactivateStaffUrl = (institution: string,
    staff: string,) => {




  return `${apiBaseUrl()}/v1/faculty/${institution}/${staff}/deactivate`
}

export const deactivateStaff = async (institution: string,
    staff: string, options?: Parameters<typeof apiFetchData>[1]): Promise<ActivateFacultyResponse> => {

  return apiFetchData<ActivateFacultyResponse>(getDeactivateStaffUrl(institution,staff),
  {
    ...options,
    method: 'PATCH'


  }
);}





export const getDeactivateStaffMutationKey = () => ['deactivateStaff'] as const;

export const getDeactivateStaffMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof deactivateStaff>>, TError,DeactivateStaffMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof deactivateStaff>>, TError,DeactivateStaffMutationVariables, TContext> => {

const mutationKey = getDeactivateStaffMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof deactivateStaff>>, DeactivateStaffMutationVariables> = (props) => {
          const {institution,staff} = props ?? {};

          return  deactivateStaff(institution,staff,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type DeactivateStaffMutationResult = NonNullable<Awaited<ReturnType<typeof deactivateStaff>>>

    export type DeactivateStaffMutationError = ErrorType<unknown>
    export type DeactivateStaffMutationVariables = {institution: string;staff: string}

    export const useDeactivateStaff = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof deactivateStaff>>, TError,DeactivateStaffMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof deactivateStaff>>,
        TError,
        DeactivateStaffMutationVariables,
        TContext
      > => {
      return useMutation(getDeactivateStaffMutationOptions(options), queryClient);
    }

export const getUpdateStaffIdUrl = (institution: string,
    staff: string,) => {




  return `${apiBaseUrl()}/v1/faculty/${institution}/${staff}/staff-id`
}

export const updateStaffId = async (institution: string,
    staff: string,
    updateFacultyStaffIdRequest: UpdateFacultyStaffIdRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<UpdateFacultyStaffIdResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<UpdateFacultyStaffIdResponse>(getUpdateStaffIdUrl(institution,staff),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateFacultyStaffIdRequest)
  }
);}





export const getUpdateStaffIdMutationKey = () => ['updateStaffId'] as const;

export const getUpdateStaffIdMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateStaffId>>, TError,UpdateStaffIdMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof updateStaffId>>, TError,UpdateStaffIdMutationVariables, TContext> => {

const mutationKey = getUpdateStaffIdMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof updateStaffId>>, UpdateStaffIdMutationVariables> = (props) => {
          const {institution,staff,data} = props ?? {};

          return  updateStaffId(institution,staff,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateStaffIdMutationResult = NonNullable<Awaited<ReturnType<typeof updateStaffId>>>
    export type UpdateStaffIdMutationBody = BodyType<UpdateFacultyStaffIdRequest>
    export type UpdateStaffIdMutationError = ErrorType<unknown>
    export type UpdateStaffIdMutationVariables = {institution: string;staff: string;data: BodyType<UpdateFacultyStaffIdRequest>}

    export const useUpdateStaffId = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateStaffId>>, TError,UpdateStaffIdMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof updateStaffId>>,
        TError,
        UpdateStaffIdMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateStaffIdMutationOptions(options), queryClient);
    }

export const getGetInstitutionUrl = (institution: string,) => {




  return `${apiBaseUrl()}/v1/institutions/${institution}`
}

/**
 * @summary Get an institution.
 */
export const getInstitution = async (institution: string, options?: Parameters<typeof apiFetchData>[1]): Promise<InstitutionResponse> => {

  return apiFetchData<InstitutionResponse>(getGetInstitutionUrl(institution),
  {
    ...options,
    method: 'GET'


  }
);}





export const getGetInstitutionQueryKey = (institution: string,) => {
    return [
    `${apiBaseUrl()}/v1/institutions/${institution}`
    ] as const;
    }


export const getGetInstitutionQueryOptions = <TData = Awaited<ReturnType<typeof getInstitution>>, TError = ErrorType<unknown>>(institution: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof getInstitution>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getGetInstitutionQueryKey(institution);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof getInstitution>>> = ({ signal }) => getInstitution(institution, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof getInstitution>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type GetInstitutionQueryResult = NonNullable<Awaited<ReturnType<typeof getInstitution>>>
export type GetInstitutionQueryError = ErrorType<unknown>


export function useGetInstitution<TData = Awaited<ReturnType<typeof getInstitution>>, TError = ErrorType<unknown>>(
 institution: string, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof getInstitution>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof getInstitution>>,
          TError,
          Awaited<ReturnType<typeof getInstitution>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useGetInstitution<TData = Awaited<ReturnType<typeof getInstitution>>, TError = ErrorType<unknown>>(
 institution: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof getInstitution>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof getInstitution>>,
          TError,
          Awaited<ReturnType<typeof getInstitution>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useGetInstitution<TData = Awaited<ReturnType<typeof getInstitution>>, TError = ErrorType<unknown>>(
 institution: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof getInstitution>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
/**
 * @summary Get an institution.
 */

export function useGetInstitution<TData = Awaited<ReturnType<typeof getInstitution>>, TError = ErrorType<unknown>>(
 institution: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof getInstitution>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getGetInstitutionQueryOptions(institution,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getUpdateInstitutionDetailsUrl = (institution: string,) => {




  return `${apiBaseUrl()}/v1/institutions/${institution}`
}

/**
 * @summary Update institution basic details
 */
export const updateInstitutionDetails = async (institution: string,
    updateInstitutionDetailsRequest: UpdateInstitutionDetailsRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<InstitutionResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<InstitutionResponse>(getUpdateInstitutionDetailsUrl(institution),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateInstitutionDetailsRequest)
  }
);}





export const getUpdateInstitutionDetailsMutationKey = () => ['updateInstitutionDetails'] as const;

export const getUpdateInstitutionDetailsMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateInstitutionDetails>>, TError,UpdateInstitutionDetailsMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof updateInstitutionDetails>>, TError,UpdateInstitutionDetailsMutationVariables, TContext> => {

const mutationKey = getUpdateInstitutionDetailsMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof updateInstitutionDetails>>, UpdateInstitutionDetailsMutationVariables> = (props) => {
          const {institution,data} = props ?? {};

          return  updateInstitutionDetails(institution,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateInstitutionDetailsMutationResult = NonNullable<Awaited<ReturnType<typeof updateInstitutionDetails>>>
    export type UpdateInstitutionDetailsMutationBody = BodyType<UpdateInstitutionDetailsRequest>
    export type UpdateInstitutionDetailsMutationError = ErrorType<unknown>
    export type UpdateInstitutionDetailsMutationVariables = {institution: string;data: BodyType<UpdateInstitutionDetailsRequest>}

    /**
 * @summary Update institution basic details
 */
export const useUpdateInstitutionDetails = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateInstitutionDetails>>, TError,UpdateInstitutionDetailsMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof updateInstitutionDetails>>,
        TError,
        UpdateInstitutionDetailsMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateInstitutionDetailsMutationOptions(options), queryClient);
    }

export const getUpdateInstitutionSlugUrl = (institution: string,) => {




  return `${apiBaseUrl()}/v1/institutions/${institution}/slug`
}

/**
 * @summary Update institution's slug
 */
export const updateInstitutionSlug = async (institution: string,
    updateInstitutionSlugRequest: UpdateInstitutionSlugRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<InstitutionResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<InstitutionResponse>(getUpdateInstitutionSlugUrl(institution),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateInstitutionSlugRequest)
  }
);}





export const getUpdateInstitutionSlugMutationKey = () => ['updateInstitutionSlug'] as const;

export const getUpdateInstitutionSlugMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateInstitutionSlug>>, TError,UpdateInstitutionSlugMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof updateInstitutionSlug>>, TError,UpdateInstitutionSlugMutationVariables, TContext> => {

const mutationKey = getUpdateInstitutionSlugMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof updateInstitutionSlug>>, UpdateInstitutionSlugMutationVariables> = (props) => {
          const {institution,data} = props ?? {};

          return  updateInstitutionSlug(institution,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateInstitutionSlugMutationResult = NonNullable<Awaited<ReturnType<typeof updateInstitutionSlug>>>
    export type UpdateInstitutionSlugMutationBody = BodyType<UpdateInstitutionSlugRequest>
    export type UpdateInstitutionSlugMutationError = ErrorType<unknown>
    export type UpdateInstitutionSlugMutationVariables = {institution: string;data: BodyType<UpdateInstitutionSlugRequest>}

    /**
 * @summary Update institution's slug
 */
export const useUpdateInstitutionSlug = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateInstitutionSlug>>, TError,UpdateInstitutionSlugMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof updateInstitutionSlug>>,
        TError,
        UpdateInstitutionSlugMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateInstitutionSlugMutationOptions(options), queryClient);
    }

export const getCreateInstitutionUrl = (organizationId: string,) => {




  return `${apiBaseUrl()}/v1/institutions/${organizationId}`
}

/**
 * @summary Create an institution in organization
 */
export const createInstitution = async (organizationId: string,
    createInstitutionRequest: CreateInstitutionRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<CreateInstitutionResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<CreateInstitutionResponse>(getCreateInstitutionUrl(organizationId),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(createInstitutionRequest)
  }
);}





export const getCreateInstitutionMutationKey = () => ['createInstitution'] as const;

export const getCreateInstitutionMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createInstitution>>, TError,CreateInstitutionMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof createInstitution>>, TError,CreateInstitutionMutationVariables, TContext> => {

const mutationKey = getCreateInstitutionMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof createInstitution>>, CreateInstitutionMutationVariables> = (props) => {
          const {organizationId,data} = props ?? {};

          return  createInstitution(organizationId,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type CreateInstitutionMutationResult = NonNullable<Awaited<ReturnType<typeof createInstitution>>>
    export type CreateInstitutionMutationBody = BodyType<CreateInstitutionRequest>
    export type CreateInstitutionMutationError = ErrorType<unknown>
    export type CreateInstitutionMutationVariables = {organizationId: string;data: BodyType<CreateInstitutionRequest>}

    /**
 * @summary Create an institution in organization
 */
export const useCreateInstitution = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createInstitution>>, TError,CreateInstitutionMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof createInstitution>>,
        TError,
        CreateInstitutionMutationVariables,
        TContext
      > => {
      return useMutation(getCreateInstitutionMutationOptions(options), queryClient);
    }

export const getPreviewInvitationUrl = (params: PreviewInvitationParams,) => {
  const normalizedParams = new URLSearchParams();

  Object.entries(params || {}).forEach(([key, value]) => {

    if (value !== undefined) {
      normalizedParams.append(key, value === null ? 'null' : String(value))
    }
  });

  const stringifiedParams = normalizedParams.toString();

  return stringifiedParams.length > 0 ? `${apiBaseUrl()}/v1/organizations/invitations?${stringifiedParams}` : `${apiBaseUrl()}/v1/organizations/invitations`
}

export const previewInvitation = async (params: PreviewInvitationParams, options?: Parameters<typeof apiFetchData>[1]): Promise<InvitationPreviewResponse> => {

  return apiFetchData<InvitationPreviewResponse>(getPreviewInvitationUrl(params),
  {
    ...options,
    method: 'GET'


  }
);}





export const getPreviewInvitationQueryKey = (params?: PreviewInvitationParams,) => {
    return [
    `${apiBaseUrl()}/v1/organizations/invitations`, ...(params ? [params] : [])
    ] as const;
    }


export const getPreviewInvitationQueryOptions = <TData = Awaited<ReturnType<typeof previewInvitation>>, TError = ErrorType<unknown>>(params: PreviewInvitationParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof previewInvitation>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getPreviewInvitationQueryKey(params);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof previewInvitation>>> = ({ signal }) => previewInvitation(params, { signal, ...requestOptions });





   return  { queryKey, queryFn, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof previewInvitation>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type PreviewInvitationQueryResult = NonNullable<Awaited<ReturnType<typeof previewInvitation>>>
export type PreviewInvitationQueryError = ErrorType<unknown>


export function usePreviewInvitation<TData = Awaited<ReturnType<typeof previewInvitation>>, TError = ErrorType<unknown>>(
 params: PreviewInvitationParams, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof previewInvitation>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof previewInvitation>>,
          TError,
          Awaited<ReturnType<typeof previewInvitation>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function usePreviewInvitation<TData = Awaited<ReturnType<typeof previewInvitation>>, TError = ErrorType<unknown>>(
 params: PreviewInvitationParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof previewInvitation>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof previewInvitation>>,
          TError,
          Awaited<ReturnType<typeof previewInvitation>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function usePreviewInvitation<TData = Awaited<ReturnType<typeof previewInvitation>>, TError = ErrorType<unknown>>(
 params: PreviewInvitationParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof previewInvitation>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function usePreviewInvitation<TData = Awaited<ReturnType<typeof previewInvitation>>, TError = ErrorType<unknown>>(
 params: PreviewInvitationParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof previewInvitation>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getPreviewInvitationQueryOptions(params,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getAcceptInvitationUrl = () => {




  return `${apiBaseUrl()}/v1/organizations/invitations/accept`
}

export const acceptInvitation = async (acceptInvitationRequest: AcceptInvitationRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<AcceptInvitationResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<AcceptInvitationResponse>(getAcceptInvitationUrl(),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(acceptInvitationRequest)
  }
);}





export const getAcceptInvitationMutationKey = () => ['acceptInvitation'] as const;

export const getAcceptInvitationMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof acceptInvitation>>, TError,AcceptInvitationMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof acceptInvitation>>, TError,AcceptInvitationMutationVariables, TContext> => {

const mutationKey = getAcceptInvitationMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof acceptInvitation>>, AcceptInvitationMutationVariables> = (props) => {
          const {data} = props ?? {};

          return  acceptInvitation(data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type AcceptInvitationMutationResult = NonNullable<Awaited<ReturnType<typeof acceptInvitation>>>
    export type AcceptInvitationMutationBody = BodyType<AcceptInvitationRequest>
    export type AcceptInvitationMutationError = ErrorType<unknown>
    export type AcceptInvitationMutationVariables = {data: BodyType<AcceptInvitationRequest>}

    export const useAcceptInvitation = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof acceptInvitation>>, TError,AcceptInvitationMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof acceptInvitation>>,
        TError,
        AcceptInvitationMutationVariables,
        TContext
      > => {
      return useMutation(getAcceptInvitationMutationOptions(options), queryClient);
    }

export const getListSubjectTypesUrl = (institution: string,
    params: ListSubjectTypesParams,) => {
  const normalizedParams = new URLSearchParams();
  const formObjectParameters = new Map<string, string>([["pageable","flatten"]]);

  Object.entries(params || {}).forEach(([key, value]) => {
    if (typeof value === 'object' && value !== null && !Array.isArray(value) && !(value instanceof Date) && formObjectParameters.has(key)) {
      const commaParts: string[] = [];
      Object.entries(value).forEach(([subKey, subValue]) => {
        const items = (Array.isArray(subValue) ? subValue : [subValue])
          .filter((v) => v !== undefined)
          .map((v) => v === null ? 'null' : v instanceof Date ? v.toISOString() : typeof v === 'object' ? JSON.stringify(v) : String(v));
        if (formObjectParameters.get(key) === 'flatten') {
          items.forEach((item) => normalizedParams.append(subKey, item));
        } else if (items.length > 0) {
          commaParts.push(subKey, ...items);
        }
      });
      if (commaParts.length > 0) {
        normalizedParams.append(key, commaParts.join(','));
      }
      return;
    }

    if (value !== undefined) {
      normalizedParams.append(key, value === null ? 'null' : String(value))
    }
  });

  const stringifiedParams = normalizedParams.toString();

  return stringifiedParams.length > 0 ? `${apiBaseUrl()}/v1/program-subjects/${institution}/subject-types?${stringifiedParams}` : `${apiBaseUrl()}/v1/program-subjects/${institution}/subject-types`
}

export const listSubjectTypes = async (institution: string,
    params: ListSubjectTypesParams, options?: Parameters<typeof apiFetchData>[1]): Promise<PageResponseSubjectTypeResponse> => {

  return apiFetchData<PageResponseSubjectTypeResponse>(getListSubjectTypesUrl(institution,params),
  {
    ...options,
    method: 'GET'


  }
);}





export const getListSubjectTypesQueryKey = (institution: string,
    params?: ListSubjectTypesParams,) => {
    return [
    `${apiBaseUrl()}/v1/program-subjects/${institution}/subject-types`, ...(params ? [params] : [])
    ] as const;
    }


export const getListSubjectTypesQueryOptions = <TData = Awaited<ReturnType<typeof listSubjectTypes>>, TError = ErrorType<unknown>>(institution: string,
    params: ListSubjectTypesParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listSubjectTypes>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getListSubjectTypesQueryKey(institution,params);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof listSubjectTypes>>> = ({ signal }) => listSubjectTypes(institution,params, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof listSubjectTypes>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ListSubjectTypesQueryResult = NonNullable<Awaited<ReturnType<typeof listSubjectTypes>>>
export type ListSubjectTypesQueryError = ErrorType<unknown>


export function useListSubjectTypes<TData = Awaited<ReturnType<typeof listSubjectTypes>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListSubjectTypesParams, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof listSubjectTypes>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof listSubjectTypes>>,
          TError,
          Awaited<ReturnType<typeof listSubjectTypes>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListSubjectTypes<TData = Awaited<ReturnType<typeof listSubjectTypes>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListSubjectTypesParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listSubjectTypes>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof listSubjectTypes>>,
          TError,
          Awaited<ReturnType<typeof listSubjectTypes>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListSubjectTypes<TData = Awaited<ReturnType<typeof listSubjectTypes>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListSubjectTypesParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listSubjectTypes>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useListSubjectTypes<TData = Awaited<ReturnType<typeof listSubjectTypes>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListSubjectTypesParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listSubjectTypes>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getListSubjectTypesQueryOptions(institution,params,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getCreateSubjectTypeUrl = (institution: string,) => {




  return `${apiBaseUrl()}/v1/program-subjects/${institution}/subject-types`
}

export const createSubjectType = async (institution: string,
    createSubjectTypeRequest: CreateSubjectTypeRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<CreateSubjectTypeResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<CreateSubjectTypeResponse>(getCreateSubjectTypeUrl(institution),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(createSubjectTypeRequest)
  }
);}





export const getCreateSubjectTypeMutationKey = () => ['createSubjectType'] as const;

export const getCreateSubjectTypeMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createSubjectType>>, TError,CreateSubjectTypeMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof createSubjectType>>, TError,CreateSubjectTypeMutationVariables, TContext> => {

const mutationKey = getCreateSubjectTypeMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof createSubjectType>>, CreateSubjectTypeMutationVariables> = (props) => {
          const {institution,data} = props ?? {};

          return  createSubjectType(institution,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type CreateSubjectTypeMutationResult = NonNullable<Awaited<ReturnType<typeof createSubjectType>>>
    export type CreateSubjectTypeMutationBody = BodyType<CreateSubjectTypeRequest>
    export type CreateSubjectTypeMutationError = ErrorType<unknown>
    export type CreateSubjectTypeMutationVariables = {institution: string;data: BodyType<CreateSubjectTypeRequest>}

    export const useCreateSubjectType = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createSubjectType>>, TError,CreateSubjectTypeMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof createSubjectType>>,
        TError,
        CreateSubjectTypeMutationVariables,
        TContext
      > => {
      return useMutation(getCreateSubjectTypeMutationOptions(options), queryClient);
    }

export const getListArchivedSubjectTypesUrl = (institution: string,
    params: ListArchivedSubjectTypesParams,) => {
  const normalizedParams = new URLSearchParams();
  const formObjectParameters = new Map<string, string>([["pageable","flatten"]]);

  Object.entries(params || {}).forEach(([key, value]) => {
    if (typeof value === 'object' && value !== null && !Array.isArray(value) && !(value instanceof Date) && formObjectParameters.has(key)) {
      const commaParts: string[] = [];
      Object.entries(value).forEach(([subKey, subValue]) => {
        const items = (Array.isArray(subValue) ? subValue : [subValue])
          .filter((v) => v !== undefined)
          .map((v) => v === null ? 'null' : v instanceof Date ? v.toISOString() : typeof v === 'object' ? JSON.stringify(v) : String(v));
        if (formObjectParameters.get(key) === 'flatten') {
          items.forEach((item) => normalizedParams.append(subKey, item));
        } else if (items.length > 0) {
          commaParts.push(subKey, ...items);
        }
      });
      if (commaParts.length > 0) {
        normalizedParams.append(key, commaParts.join(','));
      }
      return;
    }

    if (value !== undefined) {
      normalizedParams.append(key, value === null ? 'null' : String(value))
    }
  });

  const stringifiedParams = normalizedParams.toString();

  return stringifiedParams.length > 0 ? `${apiBaseUrl()}/v1/program-subjects/${institution}/subject-types/archived?${stringifiedParams}` : `${apiBaseUrl()}/v1/program-subjects/${institution}/subject-types/archived`
}

export const listArchivedSubjectTypes = async (institution: string,
    params: ListArchivedSubjectTypesParams, options?: Parameters<typeof apiFetchData>[1]): Promise<PageResponseSubjectTypeResponse> => {

  return apiFetchData<PageResponseSubjectTypeResponse>(getListArchivedSubjectTypesUrl(institution,params),
  {
    ...options,
    method: 'GET'


  }
);}





export const getListArchivedSubjectTypesQueryKey = (institution: string,
    params?: ListArchivedSubjectTypesParams,) => {
    return [
    `${apiBaseUrl()}/v1/program-subjects/${institution}/subject-types/archived`, ...(params ? [params] : [])
    ] as const;
    }


export const getListArchivedSubjectTypesQueryOptions = <TData = Awaited<ReturnType<typeof listArchivedSubjectTypes>>, TError = ErrorType<unknown>>(institution: string,
    params: ListArchivedSubjectTypesParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listArchivedSubjectTypes>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getListArchivedSubjectTypesQueryKey(institution,params);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof listArchivedSubjectTypes>>> = ({ signal }) => listArchivedSubjectTypes(institution,params, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof listArchivedSubjectTypes>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ListArchivedSubjectTypesQueryResult = NonNullable<Awaited<ReturnType<typeof listArchivedSubjectTypes>>>
export type ListArchivedSubjectTypesQueryError = ErrorType<unknown>


export function useListArchivedSubjectTypes<TData = Awaited<ReturnType<typeof listArchivedSubjectTypes>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListArchivedSubjectTypesParams, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof listArchivedSubjectTypes>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof listArchivedSubjectTypes>>,
          TError,
          Awaited<ReturnType<typeof listArchivedSubjectTypes>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListArchivedSubjectTypes<TData = Awaited<ReturnType<typeof listArchivedSubjectTypes>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListArchivedSubjectTypesParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listArchivedSubjectTypes>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof listArchivedSubjectTypes>>,
          TError,
          Awaited<ReturnType<typeof listArchivedSubjectTypes>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListArchivedSubjectTypes<TData = Awaited<ReturnType<typeof listArchivedSubjectTypes>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListArchivedSubjectTypesParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listArchivedSubjectTypes>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useListArchivedSubjectTypes<TData = Awaited<ReturnType<typeof listArchivedSubjectTypes>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListArchivedSubjectTypesParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listArchivedSubjectTypes>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getListArchivedSubjectTypesQueryOptions(institution,params,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getShowSubjectTypeUrl = (institution: string,
    subjectType: string,) => {




  return `${apiBaseUrl()}/v1/program-subjects/${institution}/subject-types/${subjectType}`
}

export const showSubjectType = async (institution: string,
    subjectType: string, options?: Parameters<typeof apiFetchData>[1]): Promise<SubjectTypeResponse> => {

  return apiFetchData<SubjectTypeResponse>(getShowSubjectTypeUrl(institution,subjectType),
  {
    ...options,
    method: 'GET'


  }
);}





export const getShowSubjectTypeQueryKey = (institution: string,
    subjectType: string,) => {
    return [
    `${apiBaseUrl()}/v1/program-subjects/${institution}/subject-types/${subjectType}`
    ] as const;
    }


export const getShowSubjectTypeQueryOptions = <TData = Awaited<ReturnType<typeof showSubjectType>>, TError = ErrorType<unknown>>(institution: string,
    subjectType: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showSubjectType>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getShowSubjectTypeQueryKey(institution,subjectType);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof showSubjectType>>> = ({ signal }) => showSubjectType(institution,subjectType, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined && subjectType !== null && subjectType !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof showSubjectType>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ShowSubjectTypeQueryResult = NonNullable<Awaited<ReturnType<typeof showSubjectType>>>
export type ShowSubjectTypeQueryError = ErrorType<unknown>


export function useShowSubjectType<TData = Awaited<ReturnType<typeof showSubjectType>>, TError = ErrorType<unknown>>(
 institution: string,
    subjectType: string, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof showSubjectType>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof showSubjectType>>,
          TError,
          Awaited<ReturnType<typeof showSubjectType>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useShowSubjectType<TData = Awaited<ReturnType<typeof showSubjectType>>, TError = ErrorType<unknown>>(
 institution: string,
    subjectType: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showSubjectType>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof showSubjectType>>,
          TError,
          Awaited<ReturnType<typeof showSubjectType>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useShowSubjectType<TData = Awaited<ReturnType<typeof showSubjectType>>, TError = ErrorType<unknown>>(
 institution: string,
    subjectType: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showSubjectType>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useShowSubjectType<TData = Awaited<ReturnType<typeof showSubjectType>>, TError = ErrorType<unknown>>(
 institution: string,
    subjectType: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showSubjectType>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getShowSubjectTypeQueryOptions(institution,subjectType,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getUpdateNameUrl = (institution: string,
    subjectType: string,) => {




  return `${apiBaseUrl()}/v1/program-subjects/${institution}/subject-types/${subjectType}`
}

export const updateName = async (institution: string,
    subjectType: string,
    updateSubjectTypeNameRequest: UpdateSubjectTypeNameRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<SubjectTypeResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<SubjectTypeResponse>(getUpdateNameUrl(institution,subjectType),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateSubjectTypeNameRequest)
  }
);}





export const getUpdateNameMutationKey = () => ['updateName'] as const;

export const getUpdateNameMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateName>>, TError,UpdateNameMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof updateName>>, TError,UpdateNameMutationVariables, TContext> => {

const mutationKey = getUpdateNameMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof updateName>>, UpdateNameMutationVariables> = (props) => {
          const {institution,subjectType,data} = props ?? {};

          return  updateName(institution,subjectType,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateNameMutationResult = NonNullable<Awaited<ReturnType<typeof updateName>>>
    export type UpdateNameMutationBody = BodyType<UpdateSubjectTypeNameRequest>
    export type UpdateNameMutationError = ErrorType<unknown>
    export type UpdateNameMutationVariables = {institution: string;subjectType: string;data: BodyType<UpdateSubjectTypeNameRequest>}

    export const useUpdateName = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateName>>, TError,UpdateNameMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof updateName>>,
        TError,
        UpdateNameMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateNameMutationOptions(options), queryClient);
    }

export const getArchiveSubjectTypeUrl = (institution: string,
    subjectType: string,) => {




  return `${apiBaseUrl()}/v1/program-subjects/${institution}/subject-types/${subjectType}/archive`
}

export const archiveSubjectType = async (institution: string,
    subjectType: string, options?: Parameters<typeof apiFetchData>[1]): Promise<SubjectTypeArchiveResponse> => {

  return apiFetchData<SubjectTypeArchiveResponse>(getArchiveSubjectTypeUrl(institution,subjectType),
  {
    ...options,
    method: 'PATCH'


  }
);}





export const getArchiveSubjectTypeMutationKey = () => ['archiveSubjectType'] as const;

export const getArchiveSubjectTypeMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof archiveSubjectType>>, TError,ArchiveSubjectTypeMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof archiveSubjectType>>, TError,ArchiveSubjectTypeMutationVariables, TContext> => {

const mutationKey = getArchiveSubjectTypeMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof archiveSubjectType>>, ArchiveSubjectTypeMutationVariables> = (props) => {
          const {institution,subjectType} = props ?? {};

          return  archiveSubjectType(institution,subjectType,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type ArchiveSubjectTypeMutationResult = NonNullable<Awaited<ReturnType<typeof archiveSubjectType>>>

    export type ArchiveSubjectTypeMutationError = ErrorType<unknown>
    export type ArchiveSubjectTypeMutationVariables = {institution: string;subjectType: string}

    export const useArchiveSubjectType = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof archiveSubjectType>>, TError,ArchiveSubjectTypeMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof archiveSubjectType>>,
        TError,
        ArchiveSubjectTypeMutationVariables,
        TContext
      > => {
      return useMutation(getArchiveSubjectTypeMutationOptions(options), queryClient);
    }

export const getUnarchiveSubjectTypeUrl = (institution: string,
    subjectType: string,) => {




  return `${apiBaseUrl()}/v1/program-subjects/${institution}/subject-types/${subjectType}/unarchive`
}

export const unarchiveSubjectType = async (institution: string,
    subjectType: string, options?: Parameters<typeof apiFetchData>[1]): Promise<SubjectTypeArchiveResponse> => {

  return apiFetchData<SubjectTypeArchiveResponse>(getUnarchiveSubjectTypeUrl(institution,subjectType),
  {
    ...options,
    method: 'PATCH'


  }
);}





export const getUnarchiveSubjectTypeMutationKey = () => ['unarchiveSubjectType'] as const;

export const getUnarchiveSubjectTypeMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof unarchiveSubjectType>>, TError,UnarchiveSubjectTypeMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof unarchiveSubjectType>>, TError,UnarchiveSubjectTypeMutationVariables, TContext> => {

const mutationKey = getUnarchiveSubjectTypeMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof unarchiveSubjectType>>, UnarchiveSubjectTypeMutationVariables> = (props) => {
          const {institution,subjectType} = props ?? {};

          return  unarchiveSubjectType(institution,subjectType,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UnarchiveSubjectTypeMutationResult = NonNullable<Awaited<ReturnType<typeof unarchiveSubjectType>>>

    export type UnarchiveSubjectTypeMutationError = ErrorType<unknown>
    export type UnarchiveSubjectTypeMutationVariables = {institution: string;subjectType: string}

    export const useUnarchiveSubjectType = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof unarchiveSubjectType>>, TError,UnarchiveSubjectTypeMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof unarchiveSubjectType>>,
        TError,
        UnarchiveSubjectTypeMutationVariables,
        TContext
      > => {
      return useMutation(getUnarchiveSubjectTypeMutationOptions(options), queryClient);
    }

export const getListProgramSubjectsUrl = (institution: string,
    program: string,
    academicStage: string,
    params: ListProgramSubjectsParams,) => {
  const normalizedParams = new URLSearchParams();
  const formObjectParameters = new Map<string, string>([["pageable","flatten"]]);

  Object.entries(params || {}).forEach(([key, value]) => {
    if (typeof value === 'object' && value !== null && !Array.isArray(value) && !(value instanceof Date) && formObjectParameters.has(key)) {
      const commaParts: string[] = [];
      Object.entries(value).forEach(([subKey, subValue]) => {
        const items = (Array.isArray(subValue) ? subValue : [subValue])
          .filter((v) => v !== undefined)
          .map((v) => v === null ? 'null' : v instanceof Date ? v.toISOString() : typeof v === 'object' ? JSON.stringify(v) : String(v));
        if (formObjectParameters.get(key) === 'flatten') {
          items.forEach((item) => normalizedParams.append(subKey, item));
        } else if (items.length > 0) {
          commaParts.push(subKey, ...items);
        }
      });
      if (commaParts.length > 0) {
        normalizedParams.append(key, commaParts.join(','));
      }
      return;
    }

    if (value !== undefined) {
      normalizedParams.append(key, value === null ? 'null' : String(value))
    }
  });

  const stringifiedParams = normalizedParams.toString();

  return stringifiedParams.length > 0 ? `${apiBaseUrl()}/v1/program-subjects/${institution}/${program}/${academicStage}?${stringifiedParams}` : `${apiBaseUrl()}/v1/program-subjects/${institution}/${program}/${academicStage}`
}

export const listProgramSubjects = async (institution: string,
    program: string,
    academicStage: string,
    params: ListProgramSubjectsParams, options?: Parameters<typeof apiFetchData>[1]): Promise<PageResponseProgramSubjectResponse> => {

  return apiFetchData<PageResponseProgramSubjectResponse>(getListProgramSubjectsUrl(institution,program,academicStage,params),
  {
    ...options,
    method: 'GET'


  }
);}





export const getListProgramSubjectsQueryKey = (institution: string,
    program: string,
    academicStage: string,
    params?: ListProgramSubjectsParams,) => {
    return [
    `${apiBaseUrl()}/v1/program-subjects/${institution}/${program}/${academicStage}`, ...(params ? [params] : [])
    ] as const;
    }


export const getListProgramSubjectsQueryOptions = <TData = Awaited<ReturnType<typeof listProgramSubjects>>, TError = ErrorType<unknown>>(institution: string,
    program: string,
    academicStage: string,
    params: ListProgramSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listProgramSubjects>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getListProgramSubjectsQueryKey(institution,program,academicStage,params);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof listProgramSubjects>>> = ({ signal }) => listProgramSubjects(institution,program,academicStage,params, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined && program !== null && program !== undefined && academicStage !== null && academicStage !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof listProgramSubjects>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ListProgramSubjectsQueryResult = NonNullable<Awaited<ReturnType<typeof listProgramSubjects>>>
export type ListProgramSubjectsQueryError = ErrorType<unknown>


export function useListProgramSubjects<TData = Awaited<ReturnType<typeof listProgramSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    academicStage: string,
    params: ListProgramSubjectsParams, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof listProgramSubjects>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof listProgramSubjects>>,
          TError,
          Awaited<ReturnType<typeof listProgramSubjects>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListProgramSubjects<TData = Awaited<ReturnType<typeof listProgramSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    academicStage: string,
    params: ListProgramSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listProgramSubjects>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof listProgramSubjects>>,
          TError,
          Awaited<ReturnType<typeof listProgramSubjects>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListProgramSubjects<TData = Awaited<ReturnType<typeof listProgramSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    academicStage: string,
    params: ListProgramSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listProgramSubjects>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useListProgramSubjects<TData = Awaited<ReturnType<typeof listProgramSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    academicStage: string,
    params: ListProgramSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listProgramSubjects>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getListProgramSubjectsQueryOptions(institution,program,academicStage,params,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getAddProgramSubjectUrl = (institution: string,
    program: string,
    academicStage: string,) => {




  return `${apiBaseUrl()}/v1/program-subjects/${institution}/${program}/${academicStage}`
}

export const addProgramSubject = async (institution: string,
    program: string,
    academicStage: string,
    addProgramSubjectRequest: AddProgramSubjectRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<AddProgramSubjectResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<AddProgramSubjectResponse>(getAddProgramSubjectUrl(institution,program,academicStage),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(addProgramSubjectRequest)
  }
);}





export const getAddProgramSubjectMutationKey = () => ['addProgramSubject'] as const;

export const getAddProgramSubjectMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof addProgramSubject>>, TError,AddProgramSubjectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof addProgramSubject>>, TError,AddProgramSubjectMutationVariables, TContext> => {

const mutationKey = getAddProgramSubjectMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof addProgramSubject>>, AddProgramSubjectMutationVariables> = (props) => {
          const {institution,program,academicStage,data} = props ?? {};

          return  addProgramSubject(institution,program,academicStage,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type AddProgramSubjectMutationResult = NonNullable<Awaited<ReturnType<typeof addProgramSubject>>>
    export type AddProgramSubjectMutationBody = BodyType<AddProgramSubjectRequest>
    export type AddProgramSubjectMutationError = ErrorType<unknown>
    export type AddProgramSubjectMutationVariables = {institution: string;program: string;academicStage: string;data: BodyType<AddProgramSubjectRequest>}

    export const useAddProgramSubject = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof addProgramSubject>>, TError,AddProgramSubjectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof addProgramSubject>>,
        TError,
        AddProgramSubjectMutationVariables,
        TContext
      > => {
      return useMutation(getAddProgramSubjectMutationOptions(options), queryClient);
    }

export const getListArchivedProgramSubjectsUrl = (institution: string,
    program: string,
    academicStage: string,
    params: ListArchivedProgramSubjectsParams,) => {
  const normalizedParams = new URLSearchParams();
  const formObjectParameters = new Map<string, string>([["pageable","flatten"]]);

  Object.entries(params || {}).forEach(([key, value]) => {
    if (typeof value === 'object' && value !== null && !Array.isArray(value) && !(value instanceof Date) && formObjectParameters.has(key)) {
      const commaParts: string[] = [];
      Object.entries(value).forEach(([subKey, subValue]) => {
        const items = (Array.isArray(subValue) ? subValue : [subValue])
          .filter((v) => v !== undefined)
          .map((v) => v === null ? 'null' : v instanceof Date ? v.toISOString() : typeof v === 'object' ? JSON.stringify(v) : String(v));
        if (formObjectParameters.get(key) === 'flatten') {
          items.forEach((item) => normalizedParams.append(subKey, item));
        } else if (items.length > 0) {
          commaParts.push(subKey, ...items);
        }
      });
      if (commaParts.length > 0) {
        normalizedParams.append(key, commaParts.join(','));
      }
      return;
    }

    if (value !== undefined) {
      normalizedParams.append(key, value === null ? 'null' : String(value))
    }
  });

  const stringifiedParams = normalizedParams.toString();

  return stringifiedParams.length > 0 ? `${apiBaseUrl()}/v1/program-subjects/${institution}/${program}/${academicStage}/listByScope-archived?${stringifiedParams}` : `${apiBaseUrl()}/v1/program-subjects/${institution}/${program}/${academicStage}/listByScope-archived`
}

export const listArchivedProgramSubjects = async (institution: string,
    program: string,
    academicStage: string,
    params: ListArchivedProgramSubjectsParams, options?: Parameters<typeof apiFetchData>[1]): Promise<PageResponseProgramSubjectResponse> => {

  return apiFetchData<PageResponseProgramSubjectResponse>(getListArchivedProgramSubjectsUrl(institution,program,academicStage,params),
  {
    ...options,
    method: 'GET'


  }
);}





export const getListArchivedProgramSubjectsQueryKey = (institution: string,
    program: string,
    academicStage: string,
    params?: ListArchivedProgramSubjectsParams,) => {
    return [
    `${apiBaseUrl()}/v1/program-subjects/${institution}/${program}/${academicStage}/listByScope-archived`, ...(params ? [params] : [])
    ] as const;
    }


export const getListArchivedProgramSubjectsQueryOptions = <TData = Awaited<ReturnType<typeof listArchivedProgramSubjects>>, TError = ErrorType<unknown>>(institution: string,
    program: string,
    academicStage: string,
    params: ListArchivedProgramSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listArchivedProgramSubjects>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getListArchivedProgramSubjectsQueryKey(institution,program,academicStage,params);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof listArchivedProgramSubjects>>> = ({ signal }) => listArchivedProgramSubjects(institution,program,academicStage,params, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined && program !== null && program !== undefined && academicStage !== null && academicStage !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof listArchivedProgramSubjects>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ListArchivedProgramSubjectsQueryResult = NonNullable<Awaited<ReturnType<typeof listArchivedProgramSubjects>>>
export type ListArchivedProgramSubjectsQueryError = ErrorType<unknown>


export function useListArchivedProgramSubjects<TData = Awaited<ReturnType<typeof listArchivedProgramSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    academicStage: string,
    params: ListArchivedProgramSubjectsParams, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof listArchivedProgramSubjects>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof listArchivedProgramSubjects>>,
          TError,
          Awaited<ReturnType<typeof listArchivedProgramSubjects>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListArchivedProgramSubjects<TData = Awaited<ReturnType<typeof listArchivedProgramSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    academicStage: string,
    params: ListArchivedProgramSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listArchivedProgramSubjects>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof listArchivedProgramSubjects>>,
          TError,
          Awaited<ReturnType<typeof listArchivedProgramSubjects>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListArchivedProgramSubjects<TData = Awaited<ReturnType<typeof listArchivedProgramSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    academicStage: string,
    params: ListArchivedProgramSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listArchivedProgramSubjects>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useListArchivedProgramSubjects<TData = Awaited<ReturnType<typeof listArchivedProgramSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    academicStage: string,
    params: ListArchivedProgramSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listArchivedProgramSubjects>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getListArchivedProgramSubjectsQueryOptions(institution,program,academicStage,params,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getShowProgramSubjectUrl = (institution: string,
    program: string,
    academicStage: string,
    id: string,) => {




  return `${apiBaseUrl()}/v1/program-subjects/${institution}/${program}/${academicStage}/${id}`
}

export const showProgramSubject = async (institution: string,
    program: string,
    academicStage: string,
    id: string, options?: Parameters<typeof apiFetchData>[1]): Promise<ProgramSubjectResponse> => {

  return apiFetchData<ProgramSubjectResponse>(getShowProgramSubjectUrl(institution,program,academicStage,id),
  {
    ...options,
    method: 'GET'


  }
);}





export const getShowProgramSubjectQueryKey = (institution: string,
    program: string,
    academicStage: string,
    id: string,) => {
    return [
    `${apiBaseUrl()}/v1/program-subjects/${institution}/${program}/${academicStage}/${id}`
    ] as const;
    }


export const getShowProgramSubjectQueryOptions = <TData = Awaited<ReturnType<typeof showProgramSubject>>, TError = ErrorType<unknown>>(institution: string,
    program: string,
    academicStage: string,
    id: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showProgramSubject>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getShowProgramSubjectQueryKey(institution,program,academicStage,id);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof showProgramSubject>>> = ({ signal }) => showProgramSubject(institution,program,academicStage,id, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined && program !== null && program !== undefined && academicStage !== null && academicStage !== undefined && id !== null && id !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof showProgramSubject>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ShowProgramSubjectQueryResult = NonNullable<Awaited<ReturnType<typeof showProgramSubject>>>
export type ShowProgramSubjectQueryError = ErrorType<unknown>


export function useShowProgramSubject<TData = Awaited<ReturnType<typeof showProgramSubject>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    academicStage: string,
    id: string, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof showProgramSubject>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof showProgramSubject>>,
          TError,
          Awaited<ReturnType<typeof showProgramSubject>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useShowProgramSubject<TData = Awaited<ReturnType<typeof showProgramSubject>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    academicStage: string,
    id: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showProgramSubject>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof showProgramSubject>>,
          TError,
          Awaited<ReturnType<typeof showProgramSubject>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useShowProgramSubject<TData = Awaited<ReturnType<typeof showProgramSubject>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    academicStage: string,
    id: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showProgramSubject>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useShowProgramSubject<TData = Awaited<ReturnType<typeof showProgramSubject>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    academicStage: string,
    id: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showProgramSubject>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getShowProgramSubjectQueryOptions(institution,program,academicStage,id,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getUpdateDescriptionUrl = (institution: string,
    program: string,
    academicStage: string,
    id: string,) => {




  return `${apiBaseUrl()}/v1/program-subjects/${institution}/${program}/${academicStage}/${id}`
}

export const updateDescription = async (institution: string,
    program: string,
    academicStage: string,
    id: string,
    updateProgramSubjectDescriptionRequest: UpdateProgramSubjectDescriptionRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<ProgramSubjectResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<ProgramSubjectResponse>(getUpdateDescriptionUrl(institution,program,academicStage,id),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateProgramSubjectDescriptionRequest)
  }
);}





export const getUpdateDescriptionMutationKey = () => ['updateDescription'] as const;

export const getUpdateDescriptionMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateDescription>>, TError,UpdateDescriptionMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof updateDescription>>, TError,UpdateDescriptionMutationVariables, TContext> => {

const mutationKey = getUpdateDescriptionMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof updateDescription>>, UpdateDescriptionMutationVariables> = (props) => {
          const {institution,program,academicStage,id,data} = props ?? {};

          return  updateDescription(institution,program,academicStage,id,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateDescriptionMutationResult = NonNullable<Awaited<ReturnType<typeof updateDescription>>>
    export type UpdateDescriptionMutationBody = BodyType<UpdateProgramSubjectDescriptionRequest>
    export type UpdateDescriptionMutationError = ErrorType<unknown>
    export type UpdateDescriptionMutationVariables = {institution: string;program: string;academicStage: string;id: string;data: BodyType<UpdateProgramSubjectDescriptionRequest>}

    export const useUpdateDescription = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateDescription>>, TError,UpdateDescriptionMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof updateDescription>>,
        TError,
        UpdateDescriptionMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateDescriptionMutationOptions(options), queryClient);
    }

export const getArchiveProgramSubjectUrl = (institution: string,
    program: string,
    academicStage: string,
    id: string,) => {




  return `${apiBaseUrl()}/v1/program-subjects/${institution}/${program}/${academicStage}/${id}/archive`
}

export const archiveProgramSubject = async (institution: string,
    program: string,
    academicStage: string,
    id: string, options?: Parameters<typeof apiFetchData>[1]): Promise<ProgramSubjectArchiveResponse> => {

  return apiFetchData<ProgramSubjectArchiveResponse>(getArchiveProgramSubjectUrl(institution,program,academicStage,id),
  {
    ...options,
    method: 'PATCH'


  }
);}





export const getArchiveProgramSubjectMutationKey = () => ['archiveProgramSubject'] as const;

export const getArchiveProgramSubjectMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof archiveProgramSubject>>, TError,ArchiveProgramSubjectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof archiveProgramSubject>>, TError,ArchiveProgramSubjectMutationVariables, TContext> => {

const mutationKey = getArchiveProgramSubjectMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof archiveProgramSubject>>, ArchiveProgramSubjectMutationVariables> = (props) => {
          const {institution,program,academicStage,id} = props ?? {};

          return  archiveProgramSubject(institution,program,academicStage,id,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type ArchiveProgramSubjectMutationResult = NonNullable<Awaited<ReturnType<typeof archiveProgramSubject>>>

    export type ArchiveProgramSubjectMutationError = ErrorType<unknown>
    export type ArchiveProgramSubjectMutationVariables = {institution: string;program: string;academicStage: string;id: string}

    export const useArchiveProgramSubject = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof archiveProgramSubject>>, TError,ArchiveProgramSubjectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof archiveProgramSubject>>,
        TError,
        ArchiveProgramSubjectMutationVariables,
        TContext
      > => {
      return useMutation(getArchiveProgramSubjectMutationOptions(options), queryClient);
    }

export const getUnarchiveProgramSubjectUrl = (institution: string,
    program: string,
    academicStage: string,
    id: string,) => {




  return `${apiBaseUrl()}/v1/program-subjects/${institution}/${program}/${academicStage}/${id}/unarchive`
}

export const unarchiveProgramSubject = async (institution: string,
    program: string,
    academicStage: string,
    id: string, options?: Parameters<typeof apiFetchData>[1]): Promise<ProgramSubjectArchiveResponse> => {

  return apiFetchData<ProgramSubjectArchiveResponse>(getUnarchiveProgramSubjectUrl(institution,program,academicStage,id),
  {
    ...options,
    method: 'PATCH'


  }
);}





export const getUnarchiveProgramSubjectMutationKey = () => ['unarchiveProgramSubject'] as const;

export const getUnarchiveProgramSubjectMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof unarchiveProgramSubject>>, TError,UnarchiveProgramSubjectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof unarchiveProgramSubject>>, TError,UnarchiveProgramSubjectMutationVariables, TContext> => {

const mutationKey = getUnarchiveProgramSubjectMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof unarchiveProgramSubject>>, UnarchiveProgramSubjectMutationVariables> = (props) => {
          const {institution,program,academicStage,id} = props ?? {};

          return  unarchiveProgramSubject(institution,program,academicStage,id,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UnarchiveProgramSubjectMutationResult = NonNullable<Awaited<ReturnType<typeof unarchiveProgramSubject>>>

    export type UnarchiveProgramSubjectMutationError = ErrorType<unknown>
    export type UnarchiveProgramSubjectMutationVariables = {institution: string;program: string;academicStage: string;id: string}

    export const useUnarchiveProgramSubject = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof unarchiveProgramSubject>>, TError,UnarchiveProgramSubjectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof unarchiveProgramSubject>>,
        TError,
        UnarchiveProgramSubjectMutationVariables,
        TContext
      > => {
      return useMutation(getUnarchiveProgramSubjectMutationOptions(options), queryClient);
    }

export const getListProgramsUrl = (institution: string,
    params?: ListProgramsParams,) => {
  const normalizedParams = new URLSearchParams();

  Object.entries(params || {}).forEach(([key, value]) => {
    const explodeParameters = ["sort"];

    if (Array.isArray(value) && explodeParameters.includes(key)) {
      value.forEach((v) => {
        normalizedParams.append(key, v === null ? 'null' : String(v));
      });
      return;
    }

    if (value !== undefined) {
      normalizedParams.append(key, value === null ? 'null' : String(value))
    }
  });

  const stringifiedParams = normalizedParams.toString();

  return stringifiedParams.length > 0 ? `${apiBaseUrl()}/v1/programs/${institution}?${stringifiedParams}` : `${apiBaseUrl()}/v1/programs/${institution}`
}

/**
 * List programs in an institution. Returns active programs by default. Set archived to true to list archived programs only.
 */
export const listPrograms = async (institution: string,
    params?: ListProgramsParams, options?: Parameters<typeof apiFetchData>[1]): Promise<PageResponseProgramResponse> => {

  return apiFetchData<PageResponseProgramResponse>(getListProgramsUrl(institution,params),
  {
    ...options,
    method: 'GET'


  }
);}





export const getListProgramsQueryKey = (institution: string,
    params?: ListProgramsParams,) => {
    return [
    `${apiBaseUrl()}/v1/programs/${institution}`, ...(params ? [params] : [])
    ] as const;
    }


export const getListProgramsQueryOptions = <TData = Awaited<ReturnType<typeof listPrograms>>, TError = ErrorType<unknown>>(institution: string,
    params?: ListProgramsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listPrograms>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getListProgramsQueryKey(institution,params);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof listPrograms>>> = ({ signal }) => listPrograms(institution,params, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof listPrograms>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ListProgramsQueryResult = NonNullable<Awaited<ReturnType<typeof listPrograms>>>
export type ListProgramsQueryError = ErrorType<unknown>


export function useListPrograms<TData = Awaited<ReturnType<typeof listPrograms>>, TError = ErrorType<unknown>>(
 institution: string,
    params: undefined |  ListProgramsParams, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof listPrograms>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof listPrograms>>,
          TError,
          Awaited<ReturnType<typeof listPrograms>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListPrograms<TData = Awaited<ReturnType<typeof listPrograms>>, TError = ErrorType<unknown>>(
 institution: string,
    params?: ListProgramsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listPrograms>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof listPrograms>>,
          TError,
          Awaited<ReturnType<typeof listPrograms>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListPrograms<TData = Awaited<ReturnType<typeof listPrograms>>, TError = ErrorType<unknown>>(
 institution: string,
    params?: ListProgramsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listPrograms>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useListPrograms<TData = Awaited<ReturnType<typeof listPrograms>>, TError = ErrorType<unknown>>(
 institution: string,
    params?: ListProgramsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listPrograms>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getListProgramsQueryOptions(institution,params,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getCreateProgramUrl = (institution: string,) => {




  return `${apiBaseUrl()}/v1/programs/${institution}`
}

/**
 * Create a program
 */
export const createProgram = async (institution: string,
    createProgramRequest: CreateProgramRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<CreateProgramResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<CreateProgramResponse>(getCreateProgramUrl(institution),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(createProgramRequest)
  }
);}





export const getCreateProgramMutationKey = () => ['createProgram'] as const;

export const getCreateProgramMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createProgram>>, TError,CreateProgramMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof createProgram>>, TError,CreateProgramMutationVariables, TContext> => {

const mutationKey = getCreateProgramMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof createProgram>>, CreateProgramMutationVariables> = (props) => {
          const {institution,data} = props ?? {};

          return  createProgram(institution,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type CreateProgramMutationResult = NonNullable<Awaited<ReturnType<typeof createProgram>>>
    export type CreateProgramMutationBody = BodyType<CreateProgramRequest>
    export type CreateProgramMutationError = ErrorType<unknown>
    export type CreateProgramMutationVariables = {institution: string;data: BodyType<CreateProgramRequest>}

    export const useCreateProgram = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createProgram>>, TError,CreateProgramMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof createProgram>>,
        TError,
        CreateProgramMutationVariables,
        TContext
      > => {
      return useMutation(getCreateProgramMutationOptions(options), queryClient);
    }

export const getCheckProgramAliasUrl = (institution: string,) => {




  return `${apiBaseUrl()}/v1/programs/${institution}/aliases/check`
}

/**
 * Check program alias availability
 */
export const checkProgramAlias = async (institution: string,
    programAliasAvailabilityRequest: ProgramAliasAvailabilityRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<ProgramAliasAvailabilityResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<ProgramAliasAvailabilityResponse>(getCheckProgramAliasUrl(institution),
  {
    ...options,
    method: 'GET',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(programAliasAvailabilityRequest)
  }
);}





export const getCheckProgramAliasQueryKey = (institution: string,
    programAliasAvailabilityRequest?: BodyType<ProgramAliasAvailabilityRequest>,) => {
    return [
    `${apiBaseUrl()}/v1/programs/${institution}/aliases/check`, programAliasAvailabilityRequest
    ] as const;
    }


export const getCheckProgramAliasQueryOptions = <TData = Awaited<ReturnType<typeof checkProgramAlias>>, TError = ErrorType<unknown>>(institution: string,
    programAliasAvailabilityRequest: BodyType<ProgramAliasAvailabilityRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkProgramAlias>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getCheckProgramAliasQueryKey(institution,programAliasAvailabilityRequest);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof checkProgramAlias>>> = ({ signal }) => checkProgramAlias(institution,programAliasAvailabilityRequest, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof checkProgramAlias>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type CheckProgramAliasQueryResult = NonNullable<Awaited<ReturnType<typeof checkProgramAlias>>>
export type CheckProgramAliasQueryError = ErrorType<unknown>


export function useCheckProgramAlias<TData = Awaited<ReturnType<typeof checkProgramAlias>>, TError = ErrorType<unknown>>(
 institution: string,
    programAliasAvailabilityRequest: BodyType<ProgramAliasAvailabilityRequest>, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkProgramAlias>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof checkProgramAlias>>,
          TError,
          Awaited<ReturnType<typeof checkProgramAlias>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useCheckProgramAlias<TData = Awaited<ReturnType<typeof checkProgramAlias>>, TError = ErrorType<unknown>>(
 institution: string,
    programAliasAvailabilityRequest: BodyType<ProgramAliasAvailabilityRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkProgramAlias>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof checkProgramAlias>>,
          TError,
          Awaited<ReturnType<typeof checkProgramAlias>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useCheckProgramAlias<TData = Awaited<ReturnType<typeof checkProgramAlias>>, TError = ErrorType<unknown>>(
 institution: string,
    programAliasAvailabilityRequest: BodyType<ProgramAliasAvailabilityRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkProgramAlias>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useCheckProgramAlias<TData = Awaited<ReturnType<typeof checkProgramAlias>>, TError = ErrorType<unknown>>(
 institution: string,
    programAliasAvailabilityRequest: BodyType<ProgramAliasAvailabilityRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkProgramAlias>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getCheckProgramAliasQueryOptions(institution,programAliasAvailabilityRequest,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getShowProgramUrl = (institution: string,
    program: string,) => {




  return `${apiBaseUrl()}/v1/programs/${institution}/${program}`
}

/**
 * Get a program
 */
export const showProgram = async (institution: string,
    program: string, options?: Parameters<typeof apiFetchData>[1]): Promise<ProgramResponse> => {

  return apiFetchData<ProgramResponse>(getShowProgramUrl(institution,program),
  {
    ...options,
    method: 'GET'


  }
);}





export const getShowProgramQueryKey = (institution: string,
    program: string,) => {
    return [
    `${apiBaseUrl()}/v1/programs/${institution}/${program}`
    ] as const;
    }


export const getShowProgramQueryOptions = <TData = Awaited<ReturnType<typeof showProgram>>, TError = ErrorType<unknown>>(institution: string,
    program: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showProgram>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getShowProgramQueryKey(institution,program);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof showProgram>>> = ({ signal }) => showProgram(institution,program, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined && program !== null && program !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof showProgram>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ShowProgramQueryResult = NonNullable<Awaited<ReturnType<typeof showProgram>>>
export type ShowProgramQueryError = ErrorType<unknown>


export function useShowProgram<TData = Awaited<ReturnType<typeof showProgram>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof showProgram>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof showProgram>>,
          TError,
          Awaited<ReturnType<typeof showProgram>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useShowProgram<TData = Awaited<ReturnType<typeof showProgram>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showProgram>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof showProgram>>,
          TError,
          Awaited<ReturnType<typeof showProgram>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useShowProgram<TData = Awaited<ReturnType<typeof showProgram>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showProgram>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useShowProgram<TData = Awaited<ReturnType<typeof showProgram>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showProgram>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getShowProgramQueryOptions(institution,program,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getUpdateProgramNameUrl = (institution: string,
    program: string,) => {




  return `${apiBaseUrl()}/v1/programs/${institution}/${program}`
}

/**
 * Update a program name
 */
export const updateProgramName = async (institution: string,
    program: string,
    updateProgramNameRequest: UpdateProgramNameRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<ProgramResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<ProgramResponse>(getUpdateProgramNameUrl(institution,program),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateProgramNameRequest)
  }
);}





export const getUpdateProgramNameMutationKey = () => ['updateProgramName'] as const;

export const getUpdateProgramNameMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateProgramName>>, TError,UpdateProgramNameMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof updateProgramName>>, TError,UpdateProgramNameMutationVariables, TContext> => {

const mutationKey = getUpdateProgramNameMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof updateProgramName>>, UpdateProgramNameMutationVariables> = (props) => {
          const {institution,program,data} = props ?? {};

          return  updateProgramName(institution,program,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateProgramNameMutationResult = NonNullable<Awaited<ReturnType<typeof updateProgramName>>>
    export type UpdateProgramNameMutationBody = BodyType<UpdateProgramNameRequest>
    export type UpdateProgramNameMutationError = ErrorType<unknown>
    export type UpdateProgramNameMutationVariables = {institution: string;program: string;data: BodyType<UpdateProgramNameRequest>}

    export const useUpdateProgramName = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateProgramName>>, TError,UpdateProgramNameMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof updateProgramName>>,
        TError,
        UpdateProgramNameMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateProgramNameMutationOptions(options), queryClient);
    }

export const getUpdateProgramAliasUrl = (institution: string,
    program: string,) => {




  return `${apiBaseUrl()}/v1/programs/${institution}/${program}/alias`
}

/**
 * Update a program alias
 */
export const updateProgramAlias = async (institution: string,
    program: string,
    updateProgramAliasRequest: UpdateProgramAliasRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<ProgramResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<ProgramResponse>(getUpdateProgramAliasUrl(institution,program),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateProgramAliasRequest)
  }
);}





export const getUpdateProgramAliasMutationKey = () => ['updateProgramAlias'] as const;

export const getUpdateProgramAliasMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateProgramAlias>>, TError,UpdateProgramAliasMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof updateProgramAlias>>, TError,UpdateProgramAliasMutationVariables, TContext> => {

const mutationKey = getUpdateProgramAliasMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof updateProgramAlias>>, UpdateProgramAliasMutationVariables> = (props) => {
          const {institution,program,data} = props ?? {};

          return  updateProgramAlias(institution,program,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateProgramAliasMutationResult = NonNullable<Awaited<ReturnType<typeof updateProgramAlias>>>
    export type UpdateProgramAliasMutationBody = BodyType<UpdateProgramAliasRequest>
    export type UpdateProgramAliasMutationError = ErrorType<unknown>
    export type UpdateProgramAliasMutationVariables = {institution: string;program: string;data: BodyType<UpdateProgramAliasRequest>}

    export const useUpdateProgramAlias = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateProgramAlias>>, TError,UpdateProgramAliasMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof updateProgramAlias>>,
        TError,
        UpdateProgramAliasMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateProgramAliasMutationOptions(options), queryClient);
    }

export const getArchiveProgramUrl = (institution: string,
    program: string,) => {




  return `${apiBaseUrl()}/v1/programs/${institution}/${program}/archive`
}

/**
 * Archive a program
 */
export const archiveProgram = async (institution: string,
    program: string, options?: Parameters<typeof apiFetchData>[1]): Promise<ProgramArchiveResponse> => {

  return apiFetchData<ProgramArchiveResponse>(getArchiveProgramUrl(institution,program),
  {
    ...options,
    method: 'PATCH'


  }
);}





export const getArchiveProgramMutationKey = () => ['archiveProgram'] as const;

export const getArchiveProgramMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof archiveProgram>>, TError,ArchiveProgramMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof archiveProgram>>, TError,ArchiveProgramMutationVariables, TContext> => {

const mutationKey = getArchiveProgramMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof archiveProgram>>, ArchiveProgramMutationVariables> = (props) => {
          const {institution,program} = props ?? {};

          return  archiveProgram(institution,program,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type ArchiveProgramMutationResult = NonNullable<Awaited<ReturnType<typeof archiveProgram>>>

    export type ArchiveProgramMutationError = ErrorType<unknown>
    export type ArchiveProgramMutationVariables = {institution: string;program: string}

    export const useArchiveProgram = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof archiveProgram>>, TError,ArchiveProgramMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof archiveProgram>>,
        TError,
        ArchiveProgramMutationVariables,
        TContext
      > => {
      return useMutation(getArchiveProgramMutationOptions(options), queryClient);
    }

export const getUnarchiveProgramUrl = (institution: string,
    program: string,) => {




  return `${apiBaseUrl()}/v1/programs/${institution}/${program}/unarchive`
}

/**
 * Restore an archived program
 */
export const unarchiveProgram = async (institution: string,
    program: string, options?: Parameters<typeof apiFetchData>[1]): Promise<ProgramArchiveResponse> => {

  return apiFetchData<ProgramArchiveResponse>(getUnarchiveProgramUrl(institution,program),
  {
    ...options,
    method: 'PATCH'


  }
);}





export const getUnarchiveProgramMutationKey = () => ['unarchiveProgram'] as const;

export const getUnarchiveProgramMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof unarchiveProgram>>, TError,UnarchiveProgramMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof unarchiveProgram>>, TError,UnarchiveProgramMutationVariables, TContext> => {

const mutationKey = getUnarchiveProgramMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof unarchiveProgram>>, UnarchiveProgramMutationVariables> = (props) => {
          const {institution,program} = props ?? {};

          return  unarchiveProgram(institution,program,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UnarchiveProgramMutationResult = NonNullable<Awaited<ReturnType<typeof unarchiveProgram>>>

    export type UnarchiveProgramMutationError = ErrorType<unknown>
    export type UnarchiveProgramMutationVariables = {institution: string;program: string}

    export const useUnarchiveProgram = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof unarchiveProgram>>, TError,UnarchiveProgramMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof unarchiveProgram>>,
        TError,
        UnarchiveProgramMutationVariables,
        TContext
      > => {
      return useMutation(getUnarchiveProgramMutationOptions(options), queryClient);
    }

export const getCheckUsnUrl = (institution: string,) => {




  return `${apiBaseUrl()}/v1/students/${institution}/usn/check`
}

/**
 * Check whether a USN is available across the entire institution.
 */
export const checkUsn = async (institution: string,
    checkUsnRequest: CheckUsnRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<CheckUsnResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<CheckUsnResponse>(getCheckUsnUrl(institution),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(checkUsnRequest)
  }
);}





export const getCheckUsnMutationKey = () => ['checkUsn'] as const;

export const getCheckUsnMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof checkUsn>>, TError,CheckUsnMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof checkUsn>>, TError,CheckUsnMutationVariables, TContext> => {

const mutationKey = getCheckUsnMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof checkUsn>>, CheckUsnMutationVariables> = (props) => {
          const {institution,data} = props ?? {};

          return  checkUsn(institution,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type CheckUsnMutationResult = NonNullable<Awaited<ReturnType<typeof checkUsn>>>
    export type CheckUsnMutationBody = BodyType<CheckUsnRequest>
    export type CheckUsnMutationError = ErrorType<unknown>
    export type CheckUsnMutationVariables = {institution: string;data: BodyType<CheckUsnRequest>}

    export const useCheckUsn = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof checkUsn>>, TError,CheckUsnMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof checkUsn>>,
        TError,
        CheckUsnMutationVariables,
        TContext
      > => {
      return useMutation(getCheckUsnMutationOptions(options), queryClient);
    }

export const getListStudentsUrl = (institution: string,
    program: string,
    _class: string,
    params?: ListStudentsParams,) => {
  const normalizedParams = new URLSearchParams();

  Object.entries(params || {}).forEach(([key, value]) => {
    const explodeParameters = ["sort"];

    if (Array.isArray(value) && explodeParameters.includes(key)) {
      value.forEach((v) => {
        normalizedParams.append(key, v === null ? 'null' : String(v));
      });
      return;
    }

    if (value !== undefined) {
      normalizedParams.append(key, value === null ? 'null' : String(value))
    }
  });

  const stringifiedParams = normalizedParams.toString();

  return stringifiedParams.length > 0 ? `${apiBaseUrl()}/v1/students/${institution}/${program}/${_class}?${stringifiedParams}` : `${apiBaseUrl()}/v1/students/${institution}/${program}/${_class}`
}

/**
 * List students in a program class. Set active to false to list inactive students. Defaults to active students.
 */
export const listStudents = async (institution: string,
    program: string,
    _class: string,
    params?: ListStudentsParams, options?: Parameters<typeof apiFetchData>[1]): Promise<PageResponseStudentResponse> => {

  return apiFetchData<PageResponseStudentResponse>(getListStudentsUrl(institution,program,_class,params),
  {
    ...options,
    method: 'GET'


  }
);}





export const getListStudentsQueryKey = (institution: string,
    program: string,
    _class: string,
    params?: ListStudentsParams,) => {
    return [
    `${apiBaseUrl()}/v1/students/${institution}/${program}/${_class}`, ...(params ? [params] : [])
    ] as const;
    }


export const getListStudentsQueryOptions = <TData = Awaited<ReturnType<typeof listStudents>>, TError = ErrorType<unknown>>(institution: string,
    program: string,
    _class: string,
    params?: ListStudentsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listStudents>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getListStudentsQueryKey(institution,program,_class,params);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof listStudents>>> = ({ signal }) => listStudents(institution,program,_class,params, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined && program !== null && program !== undefined && _class !== null && _class !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof listStudents>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ListStudentsQueryResult = NonNullable<Awaited<ReturnType<typeof listStudents>>>
export type ListStudentsQueryError = ErrorType<unknown>


export function useListStudents<TData = Awaited<ReturnType<typeof listStudents>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    _class: string,
    params: undefined |  ListStudentsParams, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof listStudents>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof listStudents>>,
          TError,
          Awaited<ReturnType<typeof listStudents>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListStudents<TData = Awaited<ReturnType<typeof listStudents>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    _class: string,
    params?: ListStudentsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listStudents>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof listStudents>>,
          TError,
          Awaited<ReturnType<typeof listStudents>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListStudents<TData = Awaited<ReturnType<typeof listStudents>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    _class: string,
    params?: ListStudentsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listStudents>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useListStudents<TData = Awaited<ReturnType<typeof listStudents>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    _class: string,
    params?: ListStudentsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listStudents>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getListStudentsQueryOptions(institution,program,_class,params,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getCreateStudentUrl = (institution: string,
    program: string,
    _class: string,) => {




  return `${apiBaseUrl()}/v1/students/${institution}/${program}/${_class}`
}

/**
 * Create a student in a program class
 */
export const createStudent = async (institution: string,
    program: string,
    _class: string,
    createStudentRequest: CreateStudentRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<CreateStudentResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<CreateStudentResponse>(getCreateStudentUrl(institution,program,_class),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(createStudentRequest)
  }
);}





export const getCreateStudentMutationKey = () => ['createStudent'] as const;

export const getCreateStudentMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createStudent>>, TError,CreateStudentMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof createStudent>>, TError,CreateStudentMutationVariables, TContext> => {

const mutationKey = getCreateStudentMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof createStudent>>, CreateStudentMutationVariables> = (props) => {
          const {institution,program,_class,data} = props ?? {};

          return  createStudent(institution,program,_class,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type CreateStudentMutationResult = NonNullable<Awaited<ReturnType<typeof createStudent>>>
    export type CreateStudentMutationBody = BodyType<CreateStudentRequest>
    export type CreateStudentMutationError = ErrorType<unknown>
    export type CreateStudentMutationVariables = {institution: string;program: string;_class: string;data: BodyType<CreateStudentRequest>}

    export const useCreateStudent = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createStudent>>, TError,CreateStudentMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof createStudent>>,
        TError,
        CreateStudentMutationVariables,
        TContext
      > => {
      return useMutation(getCreateStudentMutationOptions(options), queryClient);
    }

export const getShowStudentUrl = (institution: string,
    program: string,
    _class: string,
    usn: string,) => {




  return `${apiBaseUrl()}/v1/students/${institution}/${program}/${_class}/${usn}`
}

/**
 * Get a student by ID or USN within a program class
 */
export const showStudent = async (institution: string,
    program: string,
    _class: string,
    usn: string, options?: Parameters<typeof apiFetchData>[1]): Promise<StudentResponse> => {

  return apiFetchData<StudentResponse>(getShowStudentUrl(institution,program,_class,usn),
  {
    ...options,
    method: 'GET'


  }
);}





export const getShowStudentQueryKey = (institution: string,
    program: string,
    _class: string,
    usn: string,) => {
    return [
    `${apiBaseUrl()}/v1/students/${institution}/${program}/${_class}/${usn}`
    ] as const;
    }


export const getShowStudentQueryOptions = <TData = Awaited<ReturnType<typeof showStudent>>, TError = ErrorType<unknown>>(institution: string,
    program: string,
    _class: string,
    usn: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showStudent>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getShowStudentQueryKey(institution,program,_class,usn);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof showStudent>>> = ({ signal }) => showStudent(institution,program,_class,usn, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined && program !== null && program !== undefined && _class !== null && _class !== undefined && usn !== null && usn !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof showStudent>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ShowStudentQueryResult = NonNullable<Awaited<ReturnType<typeof showStudent>>>
export type ShowStudentQueryError = ErrorType<unknown>


export function useShowStudent<TData = Awaited<ReturnType<typeof showStudent>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    _class: string,
    usn: string, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof showStudent>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof showStudent>>,
          TError,
          Awaited<ReturnType<typeof showStudent>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useShowStudent<TData = Awaited<ReturnType<typeof showStudent>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    _class: string,
    usn: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showStudent>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof showStudent>>,
          TError,
          Awaited<ReturnType<typeof showStudent>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useShowStudent<TData = Awaited<ReturnType<typeof showStudent>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    _class: string,
    usn: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showStudent>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useShowStudent<TData = Awaited<ReturnType<typeof showStudent>>, TError = ErrorType<unknown>>(
 institution: string,
    program: string,
    _class: string,
    usn: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showStudent>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getShowStudentQueryOptions(institution,program,_class,usn,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getUpdateStudentUrl = (institution: string,
    program: string,
    _class: string,
    usn: string,) => {




  return `${apiBaseUrl()}/v1/students/${institution}/${program}/${_class}/${usn}`
}

/**
 * Update the supplied student details
 */
export const updateStudent = async (institution: string,
    program: string,
    _class: string,
    usn: string,
    updateStudentRequest: UpdateStudentRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<StudentResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<StudentResponse>(getUpdateStudentUrl(institution,program,_class,usn),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateStudentRequest)
  }
);}





export const getUpdateStudentMutationKey = () => ['updateStudent'] as const;

export const getUpdateStudentMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateStudent>>, TError,UpdateStudentMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof updateStudent>>, TError,UpdateStudentMutationVariables, TContext> => {

const mutationKey = getUpdateStudentMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof updateStudent>>, UpdateStudentMutationVariables> = (props) => {
          const {institution,program,_class,usn,data} = props ?? {};

          return  updateStudent(institution,program,_class,usn,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateStudentMutationResult = NonNullable<Awaited<ReturnType<typeof updateStudent>>>
    export type UpdateStudentMutationBody = BodyType<UpdateStudentRequest>
    export type UpdateStudentMutationError = ErrorType<unknown>
    export type UpdateStudentMutationVariables = {institution: string;program: string;_class: string;usn: string;data: BodyType<UpdateStudentRequest>}

    export const useUpdateStudent = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateStudent>>, TError,UpdateStudentMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof updateStudent>>,
        TError,
        UpdateStudentMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateStudentMutationOptions(options), queryClient);
    }

export const getActivateStudentUrl = (institution: string,
    program: string,
    _class: string,
    usn: string,) => {




  return `${apiBaseUrl()}/v1/students/${institution}/${program}/${_class}/${usn}/activate`
}

/**
 * Activate a student in a program class
 */
export const activateStudent = async (institution: string,
    program: string,
    _class: string,
    usn: string, options?: Parameters<typeof apiFetchData>[1]): Promise<StudentActivationResponse> => {

  return apiFetchData<StudentActivationResponse>(getActivateStudentUrl(institution,program,_class,usn),
  {
    ...options,
    method: 'POST'


  }
);}





export const getActivateStudentMutationKey = () => ['activateStudent'] as const;

export const getActivateStudentMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof activateStudent>>, TError,ActivateStudentMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof activateStudent>>, TError,ActivateStudentMutationVariables, TContext> => {

const mutationKey = getActivateStudentMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof activateStudent>>, ActivateStudentMutationVariables> = (props) => {
          const {institution,program,_class,usn} = props ?? {};

          return  activateStudent(institution,program,_class,usn,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type ActivateStudentMutationResult = NonNullable<Awaited<ReturnType<typeof activateStudent>>>

    export type ActivateStudentMutationError = ErrorType<unknown>
    export type ActivateStudentMutationVariables = {institution: string;program: string;_class: string;usn: string}

    export const useActivateStudent = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof activateStudent>>, TError,ActivateStudentMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof activateStudent>>,
        TError,
        ActivateStudentMutationVariables,
        TContext
      > => {
      return useMutation(getActivateStudentMutationOptions(options), queryClient);
    }

export const getDeactivateStudentUrl = (institution: string,
    program: string,
    _class: string,
    usn: string,) => {




  return `${apiBaseUrl()}/v1/students/${institution}/${program}/${_class}/${usn}/deactivate`
}

/**
 * Deactivate a student in a program class
 */
export const deactivateStudent = async (institution: string,
    program: string,
    _class: string,
    usn: string, options?: Parameters<typeof apiFetchData>[1]): Promise<StudentActivationResponse> => {

  return apiFetchData<StudentActivationResponse>(getDeactivateStudentUrl(institution,program,_class,usn),
  {
    ...options,
    method: 'POST'


  }
);}





export const getDeactivateStudentMutationKey = () => ['deactivateStudent'] as const;

export const getDeactivateStudentMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof deactivateStudent>>, TError,DeactivateStudentMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof deactivateStudent>>, TError,DeactivateStudentMutationVariables, TContext> => {

const mutationKey = getDeactivateStudentMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof deactivateStudent>>, DeactivateStudentMutationVariables> = (props) => {
          const {institution,program,_class,usn} = props ?? {};

          return  deactivateStudent(institution,program,_class,usn,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type DeactivateStudentMutationResult = NonNullable<Awaited<ReturnType<typeof deactivateStudent>>>

    export type DeactivateStudentMutationError = ErrorType<unknown>
    export type DeactivateStudentMutationVariables = {institution: string;program: string;_class: string;usn: string}

    export const useDeactivateStudent = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof deactivateStudent>>, TError,DeactivateStudentMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof deactivateStudent>>,
        TError,
        DeactivateStudentMutationVariables,
        TContext
      > => {
      return useMutation(getDeactivateStudentMutationOptions(options), queryClient);
    }

export const getUpdateStudentPhoneUrl = (institution: string,
    program: string,
    _class: string,
    usn: string,
    field: 'primaryPhoneNumber' | 'secondaryPhoneNumber' | 'fatherPrimaryPhoneNumber' | 'fatherSecondaryPhoneNumber' | 'motherPrimaryPhoneNumber' | 'motherSecondaryPhoneNumber',) => {




  return `${apiBaseUrl()}/v1/students/${institution}/${program}/${_class}/${usn}/phones/${field}`
}

/**
 * Update one phone field. Send null to clear an optional number.
 */
export const updateStudentPhone = async (institution: string,
    program: string,
    _class: string,
    usn: string,
    field: 'primaryPhoneNumber' | 'secondaryPhoneNumber' | 'fatherPrimaryPhoneNumber' | 'fatherSecondaryPhoneNumber' | 'motherPrimaryPhoneNumber' | 'motherSecondaryPhoneNumber',
    updateStudentPhoneRequest: UpdateStudentPhoneRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<StudentResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<StudentResponse>(getUpdateStudentPhoneUrl(institution,program,_class,usn,field),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateStudentPhoneRequest)
  }
);}





export const getUpdateStudentPhoneMutationKey = () => ['updateStudentPhone'] as const;

export const getUpdateStudentPhoneMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateStudentPhone>>, TError,UpdateStudentPhoneMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof updateStudentPhone>>, TError,UpdateStudentPhoneMutationVariables, TContext> => {

const mutationKey = getUpdateStudentPhoneMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof updateStudentPhone>>, UpdateStudentPhoneMutationVariables> = (props) => {
          const {institution,program,_class,usn,field,data} = props ?? {};

          return  updateStudentPhone(institution,program,_class,usn,field,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateStudentPhoneMutationResult = NonNullable<Awaited<ReturnType<typeof updateStudentPhone>>>
    export type UpdateStudentPhoneMutationBody = BodyType<UpdateStudentPhoneRequest>
    export type UpdateStudentPhoneMutationError = ErrorType<unknown>
    export type UpdateStudentPhoneMutationVariables = {institution: string;program: string;_class: string;usn: string;field: 'primaryPhoneNumber' | 'secondaryPhoneNumber' | 'fatherPrimaryPhoneNumber' | 'fatherSecondaryPhoneNumber' | 'motherPrimaryPhoneNumber' | 'motherSecondaryPhoneNumber';data: BodyType<UpdateStudentPhoneRequest>}

    export const useUpdateStudentPhone = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateStudentPhone>>, TError,UpdateStudentPhoneMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof updateStudentPhone>>,
        TError,
        UpdateStudentPhoneMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateStudentPhoneMutationOptions(options), queryClient);
    }

export const getUpdateStudentUsnUrl = (institution: string,
    program: string,
    _class: string,
    usn: string,) => {




  return `${apiBaseUrl()}/v1/students/${institution}/${program}/${_class}/${usn}/usn`
}

/**
 * Update a student’s USN
 */
export const updateStudentUsn = async (institution: string,
    program: string,
    _class: string,
    usn: string,
    updateUsnRequest: UpdateUsnRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<UpdateUsnResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<UpdateUsnResponse>(getUpdateStudentUsnUrl(institution,program,_class,usn),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateUsnRequest)
  }
);}





export const getUpdateStudentUsnMutationKey = () => ['updateStudentUsn'] as const;

export const getUpdateStudentUsnMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateStudentUsn>>, TError,UpdateStudentUsnMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof updateStudentUsn>>, TError,UpdateStudentUsnMutationVariables, TContext> => {

const mutationKey = getUpdateStudentUsnMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof updateStudentUsn>>, UpdateStudentUsnMutationVariables> = (props) => {
          const {institution,program,_class,usn,data} = props ?? {};

          return  updateStudentUsn(institution,program,_class,usn,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateStudentUsnMutationResult = NonNullable<Awaited<ReturnType<typeof updateStudentUsn>>>
    export type UpdateStudentUsnMutationBody = BodyType<UpdateUsnRequest>
    export type UpdateStudentUsnMutationError = ErrorType<unknown>
    export type UpdateStudentUsnMutationVariables = {institution: string;program: string;_class: string;usn: string;data: BodyType<UpdateUsnRequest>}

    export const useUpdateStudentUsn = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateStudentUsn>>, TError,UpdateStudentUsnMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof updateStudentUsn>>,
        TError,
        UpdateStudentUsnMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateStudentUsnMutationOptions(options), queryClient);
    }

export const getListSubjectsUrl = (institution: string,
    params: ListSubjectsParams,) => {
  const normalizedParams = new URLSearchParams();
  const formObjectParameters = new Map<string, string>([["pageable","flatten"]]);

  Object.entries(params || {}).forEach(([key, value]) => {
    if (typeof value === 'object' && value !== null && !Array.isArray(value) && !(value instanceof Date) && formObjectParameters.has(key)) {
      const commaParts: string[] = [];
      Object.entries(value).forEach(([subKey, subValue]) => {
        const items = (Array.isArray(subValue) ? subValue : [subValue])
          .filter((v) => v !== undefined)
          .map((v) => v === null ? 'null' : v instanceof Date ? v.toISOString() : typeof v === 'object' ? JSON.stringify(v) : String(v));
        if (formObjectParameters.get(key) === 'flatten') {
          items.forEach((item) => normalizedParams.append(subKey, item));
        } else if (items.length > 0) {
          commaParts.push(subKey, ...items);
        }
      });
      if (commaParts.length > 0) {
        normalizedParams.append(key, commaParts.join(','));
      }
      return;
    }

    if (value !== undefined) {
      normalizedParams.append(key, value === null ? 'null' : String(value))
    }
  });

  const stringifiedParams = normalizedParams.toString();

  return stringifiedParams.length > 0 ? `${apiBaseUrl()}/v1/subjects-catalog/${institution}?${stringifiedParams}` : `${apiBaseUrl()}/v1/subjects-catalog/${institution}`
}

export const listSubjects = async (institution: string,
    params: ListSubjectsParams, options?: Parameters<typeof apiFetchData>[1]): Promise<PageResponseSubjectResponse> => {

  return apiFetchData<PageResponseSubjectResponse>(getListSubjectsUrl(institution,params),
  {
    ...options,
    method: 'GET'


  }
);}





export const getListSubjectsQueryKey = (institution: string,
    params?: ListSubjectsParams,) => {
    return [
    `${apiBaseUrl()}/v1/subjects-catalog/${institution}`, ...(params ? [params] : [])
    ] as const;
    }


export const getListSubjectsQueryOptions = <TData = Awaited<ReturnType<typeof listSubjects>>, TError = ErrorType<unknown>>(institution: string,
    params: ListSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listSubjects>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getListSubjectsQueryKey(institution,params);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof listSubjects>>> = ({ signal }) => listSubjects(institution,params, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof listSubjects>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ListSubjectsQueryResult = NonNullable<Awaited<ReturnType<typeof listSubjects>>>
export type ListSubjectsQueryError = ErrorType<unknown>


export function useListSubjects<TData = Awaited<ReturnType<typeof listSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListSubjectsParams, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof listSubjects>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof listSubjects>>,
          TError,
          Awaited<ReturnType<typeof listSubjects>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListSubjects<TData = Awaited<ReturnType<typeof listSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listSubjects>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof listSubjects>>,
          TError,
          Awaited<ReturnType<typeof listSubjects>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListSubjects<TData = Awaited<ReturnType<typeof listSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listSubjects>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useListSubjects<TData = Awaited<ReturnType<typeof listSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listSubjects>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getListSubjectsQueryOptions(institution,params,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getCreateSubjectUrl = (institution: string,) => {




  return `${apiBaseUrl()}/v1/subjects-catalog/${institution}`
}

export const createSubject = async (institution: string,
    createSubjectRequest: CreateSubjectRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<CreateSubjectResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<CreateSubjectResponse>(getCreateSubjectUrl(institution),
  {
    ...options,
    method: 'POST',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(createSubjectRequest)
  }
);}





export const getCreateSubjectMutationKey = () => ['createSubject'] as const;

export const getCreateSubjectMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createSubject>>, TError,CreateSubjectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof createSubject>>, TError,CreateSubjectMutationVariables, TContext> => {

const mutationKey = getCreateSubjectMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof createSubject>>, CreateSubjectMutationVariables> = (props) => {
          const {institution,data} = props ?? {};

          return  createSubject(institution,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type CreateSubjectMutationResult = NonNullable<Awaited<ReturnType<typeof createSubject>>>
    export type CreateSubjectMutationBody = BodyType<CreateSubjectRequest>
    export type CreateSubjectMutationError = ErrorType<unknown>
    export type CreateSubjectMutationVariables = {institution: string;data: BodyType<CreateSubjectRequest>}

    export const useCreateSubject = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof createSubject>>, TError,CreateSubjectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof createSubject>>,
        TError,
        CreateSubjectMutationVariables,
        TContext
      > => {
      return useMutation(getCreateSubjectMutationOptions(options), queryClient);
    }

export const getCheckSubjectAliasUrl = (institution: string,) => {




  return `${apiBaseUrl()}/v1/subjects-catalog/${institution}/aliases/check`
}

export const checkSubjectAlias = async (institution: string,
    subjectAliasAvailabilityRequest: SubjectAliasAvailabilityRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<SubjectAliasAvailabilityResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<SubjectAliasAvailabilityResponse>(getCheckSubjectAliasUrl(institution),
  {
    ...options,
    method: 'GET',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(subjectAliasAvailabilityRequest)
  }
);}





export const getCheckSubjectAliasQueryKey = (institution: string,
    subjectAliasAvailabilityRequest?: BodyType<SubjectAliasAvailabilityRequest>,) => {
    return [
    `${apiBaseUrl()}/v1/subjects-catalog/${institution}/aliases/check`, subjectAliasAvailabilityRequest
    ] as const;
    }


export const getCheckSubjectAliasQueryOptions = <TData = Awaited<ReturnType<typeof checkSubjectAlias>>, TError = ErrorType<unknown>>(institution: string,
    subjectAliasAvailabilityRequest: BodyType<SubjectAliasAvailabilityRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkSubjectAlias>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getCheckSubjectAliasQueryKey(institution,subjectAliasAvailabilityRequest);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof checkSubjectAlias>>> = ({ signal }) => checkSubjectAlias(institution,subjectAliasAvailabilityRequest, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof checkSubjectAlias>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type CheckSubjectAliasQueryResult = NonNullable<Awaited<ReturnType<typeof checkSubjectAlias>>>
export type CheckSubjectAliasQueryError = ErrorType<unknown>


export function useCheckSubjectAlias<TData = Awaited<ReturnType<typeof checkSubjectAlias>>, TError = ErrorType<unknown>>(
 institution: string,
    subjectAliasAvailabilityRequest: BodyType<SubjectAliasAvailabilityRequest>, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkSubjectAlias>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof checkSubjectAlias>>,
          TError,
          Awaited<ReturnType<typeof checkSubjectAlias>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useCheckSubjectAlias<TData = Awaited<ReturnType<typeof checkSubjectAlias>>, TError = ErrorType<unknown>>(
 institution: string,
    subjectAliasAvailabilityRequest: BodyType<SubjectAliasAvailabilityRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkSubjectAlias>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof checkSubjectAlias>>,
          TError,
          Awaited<ReturnType<typeof checkSubjectAlias>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useCheckSubjectAlias<TData = Awaited<ReturnType<typeof checkSubjectAlias>>, TError = ErrorType<unknown>>(
 institution: string,
    subjectAliasAvailabilityRequest: BodyType<SubjectAliasAvailabilityRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkSubjectAlias>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useCheckSubjectAlias<TData = Awaited<ReturnType<typeof checkSubjectAlias>>, TError = ErrorType<unknown>>(
 institution: string,
    subjectAliasAvailabilityRequest: BodyType<SubjectAliasAvailabilityRequest>, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof checkSubjectAlias>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getCheckSubjectAliasQueryOptions(institution,subjectAliasAvailabilityRequest,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getListArchivedSubjectsUrl = (institution: string,
    params: ListArchivedSubjectsParams,) => {
  const normalizedParams = new URLSearchParams();
  const formObjectParameters = new Map<string, string>([["pageable","flatten"]]);

  Object.entries(params || {}).forEach(([key, value]) => {
    if (typeof value === 'object' && value !== null && !Array.isArray(value) && !(value instanceof Date) && formObjectParameters.has(key)) {
      const commaParts: string[] = [];
      Object.entries(value).forEach(([subKey, subValue]) => {
        const items = (Array.isArray(subValue) ? subValue : [subValue])
          .filter((v) => v !== undefined)
          .map((v) => v === null ? 'null' : v instanceof Date ? v.toISOString() : typeof v === 'object' ? JSON.stringify(v) : String(v));
        if (formObjectParameters.get(key) === 'flatten') {
          items.forEach((item) => normalizedParams.append(subKey, item));
        } else if (items.length > 0) {
          commaParts.push(subKey, ...items);
        }
      });
      if (commaParts.length > 0) {
        normalizedParams.append(key, commaParts.join(','));
      }
      return;
    }

    if (value !== undefined) {
      normalizedParams.append(key, value === null ? 'null' : String(value))
    }
  });

  const stringifiedParams = normalizedParams.toString();

  return stringifiedParams.length > 0 ? `${apiBaseUrl()}/v1/subjects-catalog/${institution}/archive?${stringifiedParams}` : `${apiBaseUrl()}/v1/subjects-catalog/${institution}/archive`
}

export const listArchivedSubjects = async (institution: string,
    params: ListArchivedSubjectsParams, options?: Parameters<typeof apiFetchData>[1]): Promise<PageResponseSubjectResponse> => {

  return apiFetchData<PageResponseSubjectResponse>(getListArchivedSubjectsUrl(institution,params),
  {
    ...options,
    method: 'GET'


  }
);}





export const getListArchivedSubjectsQueryKey = (institution: string,
    params?: ListArchivedSubjectsParams,) => {
    return [
    `${apiBaseUrl()}/v1/subjects-catalog/${institution}/archive`, ...(params ? [params] : [])
    ] as const;
    }


export const getListArchivedSubjectsQueryOptions = <TData = Awaited<ReturnType<typeof listArchivedSubjects>>, TError = ErrorType<unknown>>(institution: string,
    params: ListArchivedSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listArchivedSubjects>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getListArchivedSubjectsQueryKey(institution,params);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof listArchivedSubjects>>> = ({ signal }) => listArchivedSubjects(institution,params, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof listArchivedSubjects>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ListArchivedSubjectsQueryResult = NonNullable<Awaited<ReturnType<typeof listArchivedSubjects>>>
export type ListArchivedSubjectsQueryError = ErrorType<unknown>


export function useListArchivedSubjects<TData = Awaited<ReturnType<typeof listArchivedSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListArchivedSubjectsParams, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof listArchivedSubjects>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof listArchivedSubjects>>,
          TError,
          Awaited<ReturnType<typeof listArchivedSubjects>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListArchivedSubjects<TData = Awaited<ReturnType<typeof listArchivedSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListArchivedSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listArchivedSubjects>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof listArchivedSubjects>>,
          TError,
          Awaited<ReturnType<typeof listArchivedSubjects>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useListArchivedSubjects<TData = Awaited<ReturnType<typeof listArchivedSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListArchivedSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listArchivedSubjects>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useListArchivedSubjects<TData = Awaited<ReturnType<typeof listArchivedSubjects>>, TError = ErrorType<unknown>>(
 institution: string,
    params: ListArchivedSubjectsParams, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof listArchivedSubjects>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getListArchivedSubjectsQueryOptions(institution,params,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getShowSubjectUrl = (institution: string,
    subject: string,) => {




  return `${apiBaseUrl()}/v1/subjects-catalog/${institution}/${subject}`
}

export const showSubject = async (institution: string,
    subject: string, options?: Parameters<typeof apiFetchData>[1]): Promise<SubjectResponse> => {

  return apiFetchData<SubjectResponse>(getShowSubjectUrl(institution,subject),
  {
    ...options,
    method: 'GET'


  }
);}





export const getShowSubjectQueryKey = (institution: string,
    subject: string,) => {
    return [
    `${apiBaseUrl()}/v1/subjects-catalog/${institution}/${subject}`
    ] as const;
    }


export const getShowSubjectQueryOptions = <TData = Awaited<ReturnType<typeof showSubject>>, TError = ErrorType<unknown>>(institution: string,
    subject: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showSubject>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getShowSubjectQueryKey(institution,subject);



    const queryFn: QueryFunction<Awaited<ReturnType<typeof showSubject>>> = ({ signal }) => showSubject(institution,subject, { signal, ...requestOptions });





   return  { queryKey, queryFn, enabled: institution !== null && institution !== undefined && subject !== null && subject !== undefined, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof showSubject>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type ShowSubjectQueryResult = NonNullable<Awaited<ReturnType<typeof showSubject>>>
export type ShowSubjectQueryError = ErrorType<unknown>


export function useShowSubject<TData = Awaited<ReturnType<typeof showSubject>>, TError = ErrorType<unknown>>(
 institution: string,
    subject: string, options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof showSubject>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof showSubject>>,
          TError,
          Awaited<ReturnType<typeof showSubject>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useShowSubject<TData = Awaited<ReturnType<typeof showSubject>>, TError = ErrorType<unknown>>(
 institution: string,
    subject: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showSubject>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof showSubject>>,
          TError,
          Awaited<ReturnType<typeof showSubject>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useShowSubject<TData = Awaited<ReturnType<typeof showSubject>>, TError = ErrorType<unknown>>(
 institution: string,
    subject: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showSubject>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useShowSubject<TData = Awaited<ReturnType<typeof showSubject>>, TError = ErrorType<unknown>>(
 institution: string,
    subject: string, options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof showSubject>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getShowSubjectQueryOptions(institution,subject,options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







export const getUpdateSubjectUrl = (institution: string,
    subject: string,) => {




  return `${apiBaseUrl()}/v1/subjects-catalog/${institution}/${subject}`
}

export const updateSubject = async (institution: string,
    subject: string,
    updateSubjectRequest: UpdateSubjectRequest, options?: Parameters<typeof apiFetchData>[1]): Promise<SubjectResponse> => {

    const getHeaders = (h?: NonNullable<RequestInit['headers']>): Record<string, string | readonly string[]> => {
    if (!h) return {};
    if (h instanceof Headers) return Object.fromEntries(h.entries());
    if (Symbol.iterator in h) {
      return Object.fromEntries(
        Array.from(h as Iterable<Iterable<string>>, (entry) => Array.from(entry) as [string, string]),
      );
    }
    const headers: Record<string, string | readonly string[]> = {};
    for (const [name, value] of Object.entries<string | readonly string[] | undefined>(h)) {
      if (value !== undefined) headers[name] = value;
    }
    return headers;
  };
return apiFetchData<SubjectResponse>(getUpdateSubjectUrl(institution,subject),
  {
    ...options,
    method: 'PATCH',
    headers: { 'Content-Type': 'application/json', ...getHeaders(options?.headers) },
    body: JSON.stringify(updateSubjectRequest)
  }
);}





export const getUpdateSubjectMutationKey = () => ['updateSubject'] as const;

export const getUpdateSubjectMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateSubject>>, TError,UpdateSubjectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof updateSubject>>, TError,UpdateSubjectMutationVariables, TContext> => {

const mutationKey = getUpdateSubjectMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof updateSubject>>, UpdateSubjectMutationVariables> = (props) => {
          const {institution,subject,data} = props ?? {};

          return  updateSubject(institution,subject,data,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UpdateSubjectMutationResult = NonNullable<Awaited<ReturnType<typeof updateSubject>>>
    export type UpdateSubjectMutationBody = BodyType<UpdateSubjectRequest>
    export type UpdateSubjectMutationError = ErrorType<unknown>
    export type UpdateSubjectMutationVariables = {institution: string;subject: string;data: BodyType<UpdateSubjectRequest>}

    export const useUpdateSubject = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof updateSubject>>, TError,UpdateSubjectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof updateSubject>>,
        TError,
        UpdateSubjectMutationVariables,
        TContext
      > => {
      return useMutation(getUpdateSubjectMutationOptions(options), queryClient);
    }

export const getArchiveSubjectUrl = (institution: string,
    subject: string,) => {




  return `${apiBaseUrl()}/v1/subjects-catalog/${institution}/${subject}/archive`
}

export const archiveSubject = async (institution: string,
    subject: string, options?: Parameters<typeof apiFetchData>[1]): Promise<SubjectArchiveResponse> => {

  return apiFetchData<SubjectArchiveResponse>(getArchiveSubjectUrl(institution,subject),
  {
    ...options,
    method: 'PATCH'


  }
);}





export const getArchiveSubjectMutationKey = () => ['archiveSubject'] as const;

export const getArchiveSubjectMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof archiveSubject>>, TError,ArchiveSubjectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof archiveSubject>>, TError,ArchiveSubjectMutationVariables, TContext> => {

const mutationKey = getArchiveSubjectMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof archiveSubject>>, ArchiveSubjectMutationVariables> = (props) => {
          const {institution,subject} = props ?? {};

          return  archiveSubject(institution,subject,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type ArchiveSubjectMutationResult = NonNullable<Awaited<ReturnType<typeof archiveSubject>>>

    export type ArchiveSubjectMutationError = ErrorType<unknown>
    export type ArchiveSubjectMutationVariables = {institution: string;subject: string}

    export const useArchiveSubject = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof archiveSubject>>, TError,ArchiveSubjectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof archiveSubject>>,
        TError,
        ArchiveSubjectMutationVariables,
        TContext
      > => {
      return useMutation(getArchiveSubjectMutationOptions(options), queryClient);
    }

export const getUnarchiveSubjectUrl = (institution: string,
    subject: string,) => {




  return `${apiBaseUrl()}/v1/subjects-catalog/${institution}/${subject}/unarchive`
}

export const unarchiveSubject = async (institution: string,
    subject: string, options?: Parameters<typeof apiFetchData>[1]): Promise<SubjectArchiveResponse> => {

  return apiFetchData<SubjectArchiveResponse>(getUnarchiveSubjectUrl(institution,subject),
  {
    ...options,
    method: 'PATCH'


  }
);}





export const getUnarchiveSubjectMutationKey = () => ['unarchiveSubject'] as const;

export const getUnarchiveSubjectMutationOptions = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof unarchiveSubject>>, TError,UnarchiveSubjectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
): UseMutationOptions<Awaited<ReturnType<typeof unarchiveSubject>>, TError,UnarchiveSubjectMutationVariables, TContext> => {

const mutationKey = getUnarchiveSubjectMutationKey();
const {mutation: mutationOptions, request: requestOptions} = options ?
      options.mutation && 'mutationKey' in options.mutation && options.mutation.mutationKey ?
      options
      : {...options, mutation: {...options.mutation, mutationKey}}
      : {mutation: { mutationKey, }, request: undefined};




      const mutationFn: MutationFunction<Awaited<ReturnType<typeof unarchiveSubject>>, UnarchiveSubjectMutationVariables> = (props) => {
          const {institution,subject} = props ?? {};

          return  unarchiveSubject(institution,subject,requestOptions)
        }






  return  { mutationFn, ...mutationOptions }}

    export type UnarchiveSubjectMutationResult = NonNullable<Awaited<ReturnType<typeof unarchiveSubject>>>

    export type UnarchiveSubjectMutationError = ErrorType<unknown>
    export type UnarchiveSubjectMutationVariables = {institution: string;subject: string}

    export const useUnarchiveSubject = <TError = ErrorType<unknown>,
    TContext = unknown>(options?: { mutation?:UseMutationOptions<Awaited<ReturnType<typeof unarchiveSubject>>, TError,UnarchiveSubjectMutationVariables, TContext>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient): UseMutationResult<
        Awaited<ReturnType<typeof unarchiveSubject>>,
        TError,
        UnarchiveSubjectMutationVariables,
        TContext
      > => {
      return useMutation(getUnarchiveSubjectMutationOptions(options), queryClient);
    }

export const getCurrentUserUrl = () => {




  return `${apiBaseUrl()}/v1/users/me`
}

export const currentUser = async ( options?: Parameters<typeof apiFetchData>[1]): Promise<CurrentUserResponse> => {

  return apiFetchData<CurrentUserResponse>(getCurrentUserUrl(),
  {
    ...options,
    method: 'GET'


  }
);}





export const getCurrentUserQueryKey = () => {
    return [
    `${apiBaseUrl()}/v1/users/me`
    ] as const;
    }


export const getCurrentUserQueryOptions = <TData = Awaited<ReturnType<typeof currentUser>>, TError = ErrorType<unknown>>( options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof currentUser>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
) => {

const {query: queryOptions, request: requestOptions} = options ?? {};

  const queryKey =  queryOptions?.queryKey ?? getCurrentUserQueryKey();



    const queryFn: QueryFunction<Awaited<ReturnType<typeof currentUser>>> = ({ signal }) => currentUser({ signal, ...requestOptions });





   return  { queryKey, queryFn, ...queryOptions} as UseQueryOptions<Awaited<ReturnType<typeof currentUser>>, TError, TData> & { queryKey: DataTag<QueryKey, TData, TError> }
}

export type CurrentUserQueryResult = NonNullable<Awaited<ReturnType<typeof currentUser>>>
export type CurrentUserQueryError = ErrorType<unknown>


export function useCurrentUser<TData = Awaited<ReturnType<typeof currentUser>>, TError = ErrorType<unknown>>(
  options: { query:Partial<UseQueryOptions<Awaited<ReturnType<typeof currentUser>>, TError, TData>> & Pick<
        DefinedInitialDataOptions<
          Awaited<ReturnType<typeof currentUser>>,
          TError,
          Awaited<ReturnType<typeof currentUser>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  DefinedUseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useCurrentUser<TData = Awaited<ReturnType<typeof currentUser>>, TError = ErrorType<unknown>>(
  options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof currentUser>>, TError, TData>> & Pick<
        UndefinedInitialDataOptions<
          Awaited<ReturnType<typeof currentUser>>,
          TError,
          Awaited<ReturnType<typeof currentUser>>
        > , 'initialData'
      >, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }
export function useCurrentUser<TData = Awaited<ReturnType<typeof currentUser>>, TError = ErrorType<unknown>>(
  options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof currentUser>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
  ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> }

export function useCurrentUser<TData = Awaited<ReturnType<typeof currentUser>>, TError = ErrorType<unknown>>(
  options?: { query?:Partial<UseQueryOptions<Awaited<ReturnType<typeof currentUser>>, TError, TData>>, request?: SecondParameter<typeof apiFetchData>}
 , queryClient?: QueryClient
 ):  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> } {

  const queryOptions = getCurrentUserQueryOptions(options)

  const query = useQuery(queryOptions, queryClient) as  UseQueryResult<TData, TError> & { queryKey: DataTag<QueryKey, TData, TError> };

  return withQueryKey(query, queryOptions.queryKey);
}







